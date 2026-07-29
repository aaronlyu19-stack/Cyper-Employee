package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RuleUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 部分还款校验
 *
 * @author liMingLiang
 * @date 2020/4/20
 */
@Slf4j
@Component
public class CheckPartRepayPredicate implements Predicate<List<RepayOrderBo>> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private RepayCommonService repayCommonService;

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> orderBoList) {
        for (RepayOrderBo repayOrderBo : orderBoList) {
            RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
            if (repayRuleBo == null) {
                continue;
            }
            boolean orderPartRepay = false;
            for (StagePlanBo stagePlanBo : repayOrderBo.getRepayPlanBoList()) {
                boolean partRepay = repayCommonService.isPartRepayByAmt4StagePlan(stagePlanBo);
                if (!partRepay) {
                    continue;
                }
                orderPartRepay = true;
                checkByStagePlan(repayRuleBo, stagePlanBo);
            }
            checkByStageOrder(repayRuleBo, repayOrderBo, orderPartRepay);
        }
        return true;
    }

    private void checkByStageOrder(RepayRuleBo repayRuleBo, RepayOrderBo repayOrderBo, boolean orderPartRepay) {
        if (!orderPartRepay) {
            return;
        }
        if (BooleanUtils.isNotTrue(repayRuleBo.getBlockPartRepayClaimed()) && BooleanUtils.isNotTrue(repayRuleBo.getBlockPartRepayUnclaimed())) {
            return;
        }

        // 此行开始，订单是部分还款状态，并且有规则对部分还款进行阻拦
        Boolean claimed = repayOrderBo.getExistFundPayOffStagePlan();
        if (BooleanUtils.isTrue(BooleanUtils.toBooleanDefaultIfNull(claimed, true)) && BooleanUtils.isTrue(repayRuleBo.getBlockPartRepayClaimed())) {
            LogPayLoad logPayLoad = LogPayLoad.of(String.format("对资结清后订单不支持部分还款，部分还款规则校验失败，claimed:%s，blockPartRepayClaimed:%s", true, repayRuleBo.getBlockPartRepayClaimed()), true);
            LOGGER.info(logPayLoad);
            throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
        }
        if (BooleanUtils.isNotTrue(claimed) && BooleanUtils.isTrue(repayRuleBo.getBlockPartRepayUnclaimed())) {
            LogPayLoad logPayLoad = LogPayLoad.of(String.format("对资结清前订单不支持部分还款，部分还款规则校验失败，claimed:%s，blockPartRepayUnClaimed:%s", false, repayRuleBo.getBlockPartRepayUnclaimed()), true);
            LOGGER.info(logPayLoad);
            throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
        }
    }


    private void checkByStagePlan(RepayRuleBo repayRuleBo, StagePlanBo stagePlanBo) {

        //新逻辑
        if(repayRuleBo.isChangeNewRuleGrayFlag()){
            //日期相差天数
            int daysBetween = DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()), stagePlanBo.getRepaymentDate());

            if(daysBetween == 0 && BooleanUtils.isTrue(repayRuleBo.getSupportPartRepayByNormalRepay())){//还款日还款
                LogPayLoad logPayLoad = LogPayLoad.of(String.format("还款日部分还款校验失败,supportPartRepayByNormalRepay:%s",repayRuleBo.getSupportPartRepayByNormalRepay()), stagePlanBo);
                LOGGER.info(logPayLoad);
                throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
            }
            if(daysBetween > 0 && BooleanUtils.isTrue(repayRuleBo.getAppBeforePartRepayExceed())){//提前还款
                LogPayLoad logPayLoad = LogPayLoad.of(String.format("提前部分还款校验失败,appBeforePartRepayExceed:%s",repayRuleBo.getAppBeforePartRepayExceed()), stagePlanBo);
                LOGGER.info(logPayLoad);
                throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
            }
            if(daysBetween < 0 && BooleanUtils.isTrue(repayRuleBo.getSupportPartRepayByOverdueRepay())){//逾期还款
                LogPayLoad logPayLoad = LogPayLoad.of(String.format("逾期后部分还款校验失败,supportPartRepayByOverdueRepay:%s", repayRuleBo.getSupportPartRepayByOverdueRepay()), stagePlanBo);
                LOGGER.info(logPayLoad);
                throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
            }
            return;
        }

        //老逻辑
        boolean exceed = RuleUtils.dayExceed(stagePlanBo.getRepaymentDate());
        if (exceed && BooleanUtils.isTrue(repayRuleBo.getSupportPartRepayByOverdueRepay())) {
            LogPayLoad logPayLoad = LogPayLoad.of(String.format("逾期还款支持部分还款，部分还款校验失败，exceed:%s，supportPartRepayByOverdueRepay:%s", true, repayRuleBo.getSupportPartRepayByOverdueRepay()), stagePlanBo);
            LOGGER.info(logPayLoad);
            throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
        }
        if (!exceed && BooleanUtils.isTrue(repayRuleBo.getSupportPartRepayByNormalRepay())) {
            LogPayLoad logPayLoad = LogPayLoad.of(String.format("正常还款支持部分还款，部分还款校验失败，exceed:%s，supportPartRepayByNormalRepay:%s", false, repayRuleBo.getSupportPartRepayByNormalRepay()), stagePlanBo);
            LOGGER.info(logPayLoad);
            throw new RepayFrontBizException(ErrorResponseConstants.PART_REPAY_NOT_SUPPORT, JSON.toJSONString(logPayLoad));
        }
    }
}
