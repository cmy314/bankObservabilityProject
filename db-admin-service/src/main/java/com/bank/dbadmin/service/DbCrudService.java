package com.bank.dbadmin.service;

import com.bank.dbadmin.api.DbAdminDtos;
import com.bank.dbadmin.config.DbAdminProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class DbCrudService {
    private static final Pattern SAFE_IDENT = Pattern.compile("^[a-zA-Z0-9_]+$");
    private static final String PK = "id";

    private final JdbcTemplate jdbcTemplate;
    private final DbAdminProperties props;

    public DbCrudService(JdbcTemplate jdbcTemplate, DbAdminProperties props) {
        this.jdbcTemplate = jdbcTemplate;
        this.props = props;
    }

    public List<String> allowedTables() {
        return List.copyOf(props.getAllowedTables());
    }

    /**
     * 表结构（用于管理端表单渲染）。
     */
    public List<DbAdminDtos.ColumnInfo> listColumns(String table) {
        String t = assertTable(table);
        String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_KEY, EXTRA "
                + "FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? "
                + "ORDER BY ORDINAL_POSITION";
        return jdbcTemplate.query(sql, (rs, rn) -> {
            String extra = rs.getString("EXTRA");
            boolean ai = extra != null && extra.toLowerCase().contains("auto_increment");
            return new DbAdminDtos.ColumnInfo(
                    rs.getString("COLUMN_NAME"),
                    rs.getString("DATA_TYPE"),
                    "PRI".equalsIgnoreCase(rs.getString("COLUMN_KEY")),
                    ai
            );
        }, t);
    }

    public PageResult page(String table, Integer page, Integer size) {
        String t = assertTable(table);
        int pageSize = size == null || size < 1 ? props.getDefaultPageSize() : size;
        pageSize = Math.min(pageSize, props.getMaxPageSize());
        int p = page == null ? 0 : Math.max(page, 0);
        long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `" + t + "`", Long.class);
        int offset = p * pageSize;
        String sql = "SELECT * FROM `" + t + "` ORDER BY `" + PK + "` LIMIT ? OFFSET ?";
        List<Map<String, Object>> content = jdbcTemplate.query(sql, (rs, rn) -> mapRow(rs), pageSize, offset);
        long totalPages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;
        return new PageResult(content, total, p, pageSize, totalPages);
    }

    public Map<String, Object> insert(String table, Map<String, Object> row) {
        String t = assertTable(table);
        if (row == null || row.isEmpty()) {
            throw new IllegalArgumentException("插入数据不能为空");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (!isSafeColumn(e.getKey())) {
                throw new IllegalArgumentException("非法列名: " + e.getKey());
            }
            data.put(e.getKey(), e.getValue());
        }
        data.remove(PK);

        List<String> cols = new ArrayList<>(data.keySet());
        if (cols.isEmpty()) {
            throw new IllegalArgumentException("无有效列可插入");
        }
        StringBuilder ph = new StringBuilder();
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) {
                ph.append(",");
            }
            ph.append("?");
        }
        String sql = "INSERT INTO `" + t + "` (`" + String.join("`,`", cols) + "`) VALUES (" + ph + ")";
        Object[] args = cols.stream().map(data::get).toArray();
        jdbcTemplate.update(sql, args);
        Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return Map.of("id", id == null ? 0L : id, "message", "插入成功");
    }

    public Map<String, Object> update(String table, long id, Map<String, Object> row) {
        String t = assertTable(table);
        if (row == null || row.isEmpty()) {
            throw new IllegalArgumentException("更新数据不能为空");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (!isSafeColumn(e.getKey())) {
                throw new IllegalArgumentException("非法列名: " + e.getKey());
            }
            if (PK.equalsIgnoreCase(e.getKey())) {
                continue;
            }
            data.put(e.getKey(), e.getValue());
        }
        if (data.isEmpty()) {
            throw new IllegalArgumentException("没有可更新字段");
        }
        List<String> cols = new ArrayList<>(data.keySet());
        StringBuilder sql = new StringBuilder("UPDATE `").append(t).append("` SET ");
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("`").append(cols.get(i)).append("` = ?");
        }
        sql.append(" WHERE `").append(PK).append("` = ?");
        List<Object> args = new ArrayList<>();
        for (String c : cols) {
            args.add(data.get(c));
        }
        args.add(id);
        int n = jdbcTemplate.update(sql.toString(), args.toArray());
        return Map.of("updated", n, "message", n > 0 ? "更新成功" : "未找到记录");
    }

    public Map<String, Object> delete(String table, long id) {
        String t = assertTable(table);
        int n = jdbcTemplate.update("DELETE FROM `" + t + "` WHERE `" + PK + "` = ?", id);
        return Map.of("deleted", n, "message", n > 0 ? "删除成功" : "未找到记录");
    }

    private String assertTable(String table) {
        if (table == null || table.isBlank()) {
            throw new IllegalArgumentException("表名不能为空");
        }
        String u = table.trim();
        if (!SAFE_IDENT.matcher(u).matches()) {
            throw new IllegalArgumentException("非法表名");
        }
        Set<String> allowed = Set.copyOf(props.getAllowedTables());
        if (!allowed.contains(u)) {
            throw new IllegalArgumentException("表未开放: " + u);
        }
        return u;
    }

    private boolean isSafeColumn(String col) {
        return col != null && SAFE_IDENT.matcher(col).matches();
    }

    private Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int n = md.getColumnCount();
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 1; i <= n; i++) {
            String label = md.getColumnLabel(i);
            m.put(label, convert(rs.getObject(i)));
        }
        return m;
    }

    private Object convert(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Timestamp ts) {
            return LocalDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault()).toString();
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate().toString();
        }
        if (v instanceof java.util.Date d) {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(d);
        }
        if (v instanceof byte[] b) {
            return java.util.Base64.getEncoder().encodeToString(b);
        }
        if (v instanceof BigDecimal bd) {
            return bd.toPlainString();
        }
        return v;
    }

    public record PageResult(
            List<Map<String, Object>> content,
            long totalElements,
            int page,
            int size,
            long totalPages
    ) {}
}
