package cn.caijiajia.fundcore.service.fundcore.setdefaultcard;

import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 设置默认卡
 */
@Component
public class SetDefaultCardFactory {
    @Autowired
    private DefaultSetCardService defaultSetCardService;
    @Autowired
    private List<ISetDefaultCardService> services;

    public CardResp setDefaultCard(CardReq cardReq) {
        BankEnum bankEnum = BankEnum.valueOf(cardReq.getBankEnum().name());
        ISetDefaultCardService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultSetCardService);
        return service.setDefaultCard(cardReq);
    }
}
