package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.IFundConfigRepayChecks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/20
 *
 * 灵活还款校验
 */
@Service
public class FundConfigAnyRepayCheckService implements IFundConfigRepayChecks {

    @Autowired
    private List<IAnyRepayCheck> iAnyRepayChecks;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 判断assetId，是否已灵活还款结尾
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        return repayTransBo.getAssetId().contains("LHHK");
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iAnyRepayChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductFlexibleRepayCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.ANY_REPAY;
    }


}
