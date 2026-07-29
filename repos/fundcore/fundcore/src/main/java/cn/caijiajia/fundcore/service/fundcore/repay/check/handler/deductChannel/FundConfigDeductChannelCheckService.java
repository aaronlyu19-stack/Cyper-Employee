package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.deductChannel;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.IFundConfigRepayChecks;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.fundconfig.common.workshop.constant.HbSharePaymentProtocolSceneEnum;

import java.util.Comparator;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/20
 * 扣款渠道及协议支付配置
 */
@Service
public class FundConfigDeductChannelCheckService implements IFundConfigRepayChecks {

    @Autowired
    private List<IDeductChannelCheck> iDeductChannelChecks;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 判断还款是否需要协议共享
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        List<String> hbSharePaymentProtocolScenes = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule().getHbSharePaymentProtocolScenes();
        return CollectionUtils.isNotEmpty(hbSharePaymentProtocolScenes) && hbSharePaymentProtocolScenes.contains(HbSharePaymentProtocolSceneEnum.SHARE_IN_REPAY.name());
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iDeductChannelChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.DEDUCT_CHANNEL;
    }


}
