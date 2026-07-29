package cn.caijiajia.fundcore.service.fundcore.repay.check.factory;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedChangeBindCardService;
import cn.caijiajia.fundcore.service.standard.bo.ChangeRepayCardResult;
import cn.caijiajia.fundcore.service.standard.common.ChangeRepayCardService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CheckNeedChangeBindCardServiceFactory {

    @Autowired
    private List<ICheckNeedChangeBindCardService> serviceList;
    @Autowired
    private ChangeRepayCardService defaultService;

    public ChangeRepayCardResult changeRepayCard(RepayTransBo repayTransBo) {
        BankEnum bankEnum = BankEnum.valueOf(repayTransBo.getBank());
        ICheckNeedChangeBindCardService service = ServiceSupportUtils.getAnalysisService(serviceList, bankEnum, defaultService);
        return service.changeRepayCard(repayTransBo);
    }

}
