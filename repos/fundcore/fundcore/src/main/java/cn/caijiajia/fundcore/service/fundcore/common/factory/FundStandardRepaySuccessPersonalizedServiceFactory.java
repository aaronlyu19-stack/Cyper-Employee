package cn.caijiajia.fundcore.service.fundcore.common.factory;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.IFundStandardRepaySuccessPersonalizedService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.imp.DefaultRepaySuccessPersonalizedServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 标准化还款成功个性化操作接口工厂
 *
 * @author liuchenglong
 * @date 2022/07/07/11:38
 */
@Component
public class FundStandardRepaySuccessPersonalizedServiceFactory {

    @Autowired
    private DefaultRepaySuccessPersonalizedServiceImpl defaultService;
    @Autowired
    private List<IFundStandardRepaySuccessPersonalizedService> services;

    public String assembleExtraParam(String bizSerial, StagePlan stagePlan,
                                     Integer repayTotal, BigDecimal subtractAmount,
                                     StagePlanStatusEnum stagePlanStatusEnum,
                                     RepayTransBo repayTransBo) {
        return getIncomeNotifyPersonalizedService(repayTransBo.getBank())
                .assembleExtraParam(bizSerial, stagePlan,
                        repayTotal, subtractAmount,
                        stagePlanStatusEnum, repayTransBo);
    }

    public IFundStandardRepaySuccessPersonalizedService getIncomeNotifyPersonalizedService(String bank) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService);
    }
}
