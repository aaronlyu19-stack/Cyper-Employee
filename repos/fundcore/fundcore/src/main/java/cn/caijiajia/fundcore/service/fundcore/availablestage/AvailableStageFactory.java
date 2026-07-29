package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AvailableStageFactory {
    @Autowired
    private DefaultAvailableStageService defaultAvailableStageService;
    @Autowired
    private List<IAvailableStageService> services;

    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq req) {
        BankEnum bankEnum = BankEnum.valueOf(req.getBank());
        IAvailableStageService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultAvailableStageService);
        return service.getAvailableStages(req);
    }
}
