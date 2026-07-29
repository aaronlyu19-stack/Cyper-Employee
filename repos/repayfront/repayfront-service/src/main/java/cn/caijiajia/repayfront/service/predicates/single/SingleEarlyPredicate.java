package cn.caijiajia.repayfront.service.predicates.single;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import com.google.common.base.Strings;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.REPAY_ANY_REPAY;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 单期提前非结清
 */
@Component
public class SingleEarlyPredicate implements Predicate<StagePlanBo> {

    @Autowired
    private Configs configs;

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();
        //走新校验逻辑，只有是提前还当前时才进行校验，提前还未来期不进行校验
        if(repayRuleBo.isChangeNewRuleGrayFlag()){
            if(stagePlanBo.getDays() > 0
                    && DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()),stagePlanBo.getBeforePlanRepaymentDate()) <= 0){
                //校验
                checkStagePlan(repayRuleBo,stagePlanBo);
            }
            return true;
        }

        //老逻辑，提前还款就进行校验
        if (stagePlanBo.getDays() > 0) {
            //校验
            checkStagePlan(repayRuleBo,stagePlanBo);
        }

        return true;
    }

    /**
     * 提前还当期校验
     * @param repayRuleBo 还款规则
     * @param stagePlanBo 分期信息
     */
    private void checkStagePlan(RepayRuleBo repayRuleBo, StagePlanBo stagePlanBo) {
        // 如果配置了不允许单笔提前结清  或 提前结清天数不满足，不允许还款
        if ((repayRuleBo.getEarlyRepay() != null && repayRuleBo.getEarlyRepay())
                || isAllowSingleEarlyRepay(repayRuleBo, stagePlanBo.getDays())) {

            // 随借随还话术特殊设置
            if ("ANY_REPAY".equals(stagePlanBo.getProductType())) {
                throw new RepayFrontBizException(REPAY_ANY_REPAY);
            }

            String errMsg = getNoCanRepayMsg(stagePlanBo.getAssetBank(), stagePlanBo.getAssetId());
            if (Strings.isNullOrEmpty(errMsg)) {
                errMsg = ErrorResponseConstants.SINGLE_EARLY_REPAY.getMsg();
            }

            throw new RepayFrontBizException(ErrorResponseConstants.SINGLE_EARLY_REPAY.getCode(), errMsg);
        }
    }

    private boolean isAllowSingleEarlyRepay(RepayRuleBo repayRuleBo, Integer days) {
        if (repayRuleBo.getEarlyRepayLimitDays() != null && repayRuleBo.getEarlyRepayLimitDays() > -1
                && days.compareTo(repayRuleBo.getEarlyRepayLimitDays()) > 0) {
            // true表示要置灰
            return true;
        }

        return false;
    }

    public String getNoCanRepayMsg(String bank, String assetId) {
        String key = new StringBuilder(bank).append("-").append(assetId).toString();

        if (configs.getNotSupportRepayMsgMap() != null && configs.getNotSupportRepayMsgMap().get(key) != null) {
            return configs.getNotSupportRepayMsgMap().get(key).getSingleEarlyMsg();
        }

        return null;
    }

}
