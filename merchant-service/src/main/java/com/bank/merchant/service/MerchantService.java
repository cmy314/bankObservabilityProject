package com.bank.merchant.service;

import com.bank.merchant.api.MerchantDtos;

public abstract class MerchantService {
    public abstract MerchantDtos.OnboardResponse onboard(MerchantDtos.OnboardRequest request);

    public abstract MerchantDtos.RateConfigResponse rateConfig(MerchantDtos.RateConfigRequest request);

    public abstract MerchantDtos.SettlementResponse settlement(MerchantDtos.SettlementRequest request);

    public abstract MerchantDtos.MerchantListResponse merchantList();

    public abstract MerchantDtos.RateTableResponse rateTable(MerchantDtos.RateTableRequest request);

    public abstract MerchantDtos.SettlementOverviewResponse settlementOverview(MerchantDtos.SettlementOverviewRequest request);

    public abstract MerchantDtos.RecordPaymentResponse recordPayment(MerchantDtos.RecordPaymentRequest request);
}
