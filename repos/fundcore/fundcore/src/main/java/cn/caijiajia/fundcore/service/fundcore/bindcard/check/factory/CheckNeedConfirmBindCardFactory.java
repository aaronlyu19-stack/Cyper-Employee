package cn.caijiajia.fundcore.service.fundcore.bindcard.check.factory;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.fundcore.bo.common.NeedConfirmBindCardResult;
import cn.caijiajia.fundcore.service.fundcore.bindcard.check.ICheckNeedConfirmBindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.check.impl.CheckNeedConfirmBindCardService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CheckNeedConfirmBindCardFactory {
    @Autowired
    private List<ICheckNeedConfirmBindCardService> serviceList;
    @Autowired
    private CheckNeedConfirmBindCardService defaultService;

    public NeedConfirmBindCardResult checkNeedConfirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        BankEnum bankEnum = BankEnum.valueOf(confirmBindCardReq.getBank());
        ICheckNeedConfirmBindCardService service = ServiceSupportUtils.getAnalysisService(serviceList, bankEnum, defaultService);
        return service.checkNeedConfirmBindCard(confirmBindCardReq);
    }
}
