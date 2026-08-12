package com.bank.dbadmin.api;

import com.bank.dbadmin.config.DbAdminProperties;
import com.bank.dbadmin.security.AdminTokenService;
import com.bank.dbadmin.service.DbCrudService;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class DbAdminController {
    private static final String HDR = "X-Db-Admin-Token";
    private final DbAdminProperties props;
    private final AdminTokenService tokenService;
    private final DbCrudService crudService;

    public DbAdminController(DbAdminProperties props, AdminTokenService tokenService, DbCrudService crudService) {
        this.props = props;
        this.tokenService = tokenService;
        this.crudService = crudService;
    }

    @PostMapping("/db/login")
    public ResponseEntity<DbAdminDtos.LoginResponse> login(@Valid @RequestBody DbAdminDtos.LoginRequest request) {
        if (!props.getUsername().equals(request.username().trim()) || !props.getPassword().equals(request.password())) {
            return ResponseEntity.status(401).body(new DbAdminDtos.LoginResponse(null, 0, "账号或密码错误"));
        }
        String token = tokenService.issueToken();
        return ResponseEntity.ok(new DbAdminDtos.LoginResponse(
                token,
                props.getTokenTtlSeconds(),
                "登录成功"
        ));
    }

    @PostMapping("/db/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader(value = HDR, required = false) String token) {
        tokenService.invalidate(token);
        return ResponseEntity.ok(Map.of("message", "已登出"));
    }

    @PostMapping("/db/tables")
    public ResponseEntity<DbAdminDtos.TablesResponse> tables(@RequestHeader(value = HDR) String token) {
        tokenService.validate(token);
        return ResponseEntity.ok(new DbAdminDtos.TablesResponse(crudService.allowedTables()));
    }

    @PostMapping("/db/columns")
    public ResponseEntity<DbAdminDtos.ColumnsResponse> columns(
            @RequestHeader(value = HDR) String token,
            @Valid @RequestBody DbAdminDtos.ColumnsRequest body) {
        tokenService.validate(token);
        return ResponseEntity.ok(new DbAdminDtos.ColumnsResponse(crudService.listColumns(body.table())));
    }

    @PostMapping("/db/page")
    public ResponseEntity<DbCrudService.PageResult> page(
            @RequestHeader(value = HDR) String token,
            @Valid @RequestBody DbAdminDtos.PageRequest body) {
        tokenService.validate(token);
        return ResponseEntity.ok(crudService.page(body.table(), body.page(), body.size()));
    }

    @PostMapping("/db/insert")
    public ResponseEntity<Map<String, Object>> insert(
            @RequestHeader(value = HDR) String token,
            @Valid @RequestBody DbAdminDtos.InsertRequest body) {
        tokenService.validate(token);
        return ResponseEntity.ok(crudService.insert(body.table(), body.row()));
    }

    @PostMapping("/db/update")
    public ResponseEntity<Map<String, Object>> update(
            @RequestHeader(value = HDR) String token,
            @Valid @RequestBody DbAdminDtos.UpdateRequest body) {
        tokenService.validate(token);
        return ResponseEntity.ok(crudService.update(body.table(), body.id(), body.row()));
    }

    @PostMapping("/db/delete")
    public ResponseEntity<Map<String, Object>> delete(
            @RequestHeader(value = HDR) String token,
            @Valid @RequestBody DbAdminDtos.DeleteRequest body) {
        tokenService.validate(token);
        return ResponseEntity.ok(crudService.delete(body.table(), body.id()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage() == null ? "错误" : ex.getMessage()));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> dataErr(DataAccessException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : "数据库操作失败"));
    }
}
