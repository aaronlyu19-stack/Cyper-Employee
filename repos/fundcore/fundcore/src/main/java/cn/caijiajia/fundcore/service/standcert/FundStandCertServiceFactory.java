package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FundStandCertServiceFactory {

    @Autowired
    private List<FundStandSettleCertOperationService> fundStandSettleCertOperationServices;

    @Autowired
    private FundStandCertService fundStandCertService;

    public FundStandSettleCertOperationService getOperationService(OrderSettleCertApplyReq req) {
        FundStandSettleCertOperationService fundStandSettleCertOperationService = fundStandSettleCertOperationServices.stream().filter(service -> service.support(req)).findFirst().orElse(fundStandCertService);
        return fundStandSettleCertOperationService;
    }

}