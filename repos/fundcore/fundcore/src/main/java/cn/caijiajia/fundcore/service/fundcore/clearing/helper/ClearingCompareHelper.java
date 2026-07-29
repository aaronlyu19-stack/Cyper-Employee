package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.domain.RepayPlanSnapshot;
import cn.caijiajia.fundcore.domain.SubRepayPlanSnapshot;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * @author MJC
 * @create 2021/11/16
 * @desc 二清比对助手
 **/
public class ClearingCompareHelper {

    /**
     * 比对还款成功的字段
     */
    public static final List<Function<RepayPlanItemBo, Object>> COMPARE_REPAY_SUCCESS = Arrays.asList(RepayPlanItemBo::getHbStatus, RepayPlanItemBo::getFundStatus,
            RepayPlanItemBo::getHbRepaidTime, RepayPlanItemBo::getFundRepaidTime,
            RepayPlanItemBo::getDuePrincipal, RepayPlanItemBo::getDueInterest, RepayPlanItemBo::getDuePenalty, RepayPlanItemBo::getDueFee,
            RepayPlanItemBo::getDueReduAmount, RepayPlanItemBo::getDueCharge, RepayPlanItemBo::getDueBreachOverdue, RepayPlanItemBo::getDueBreachEarlySettle, RepayPlanItemBo::getDueAmcServiceFee,
            RepayPlanItemBo::getActualRepaidPrincipal, RepayPlanItemBo::getActualRepaidInterest, RepayPlanItemBo::getActualRepaidPenalty, RepayPlanItemBo::getActualRepaidFee,
            RepayPlanItemBo::getActualRepaidCharge, RepayPlanItemBo::getActualRepaidBreachOverdue, RepayPlanItemBo::getActualRepaidBreachEarlySettle, RepayPlanItemBo::getActualRepaidAmcServiceFee);

    /**
     * 比对子借据还款成功的字段
     */
    public static final List<Function<SubRepayPlanItemBo, Object>> SUB_COMPARE_REPAY_SUCCESS = Arrays.asList(SubRepayPlanItemBo::getHbStatus, SubRepayPlanItemBo::getFundStatus,
            SubRepayPlanItemBo::getHbRepaidTime, SubRepayPlanItemBo::getFundRepaidTime,
            SubRepayPlanItemBo::getDuePrincipal, SubRepayPlanItemBo::getDueInterest, SubRepayPlanItemBo::getDuePenalty, SubRepayPlanItemBo::getDueFee,
            SubRepayPlanItemBo::getDueReduAmount, SubRepayPlanItemBo::getDueCharge, SubRepayPlanItemBo::getDueBreachOverdue, SubRepayPlanItemBo::getDueBreachEarlySettle,
            SubRepayPlanItemBo::getActualRepaidPrincipal, SubRepayPlanItemBo::getActualRepaidInterest, SubRepayPlanItemBo::getActualRepaidPenalty, SubRepayPlanItemBo::getActualRepaidFee,
            SubRepayPlanItemBo::getActualRepaidCharge, SubRepayPlanItemBo::getActualRepaidBreachOverdue, SubRepayPlanItemBo::getActualRepaidBreachEarlySettle);


    /**
     * 比对还款成功的字段
     */
    public static final List<Function<RepayPlanItemBo, Object>> COMPARE_ACTUAL_CHANGE = Arrays.asList(
            RepayPlanItemBo::getActualRepaidPrincipal, RepayPlanItemBo::getActualRepaidInterest, RepayPlanItemBo::getActualRepaidPenalty, RepayPlanItemBo::getActualRepaidFee,
            RepayPlanItemBo::getActualRepaidCharge, RepayPlanItemBo::getActualRepaidBreachOverdue, RepayPlanItemBo::getActualRepaidBreachEarlySettle, RepayPlanItemBo::getActualLabel);

    /**
     * 比对两个还款计划的成分是否相等
     * 针对 还款成功时同步资方应还 未还 实结成分，和其他类似状态等字段
     *
     * @param source
     * @param target
     * @return 存在变更的属性返回true  否则返回为false
     */
    public static boolean checkIfChangeRepayPlan(RepayPlanItemBo source, RepayPlanItemBo target, List<Function<RepayPlanItemBo, Object>> functionList) {
        if (CollectionUtils.isEmpty(functionList)) {
            return true;
        }

        // 表中已存在的数据 资方状态是结清，并且实还总金额大于0 则不会在更新当前还款计划
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == target.getFundStatus() && Optional.ofNullable(target.getUnpaidTotalAmount()).orElse(0) == 0
                && target.getVersion() > 0) {
            return false;
        }

        return ifChangeComponent(source, target, functionList);
    }

    /**
     * 比对两个还款计划的成分是否相等
     * 针对 还款成功时同步资方应还 未还 实结成分，和其他类似状态等字段
     *
     * @param source
     * @param target
     * @return 存在变更的属性返回true  否则返回为false
     */
    public static boolean checkIfChangeSubRepayPlan(SubRepayPlanItemBo source, SubRepayPlanItemBo target, List<Function<SubRepayPlanItemBo, Object>> functionList) {
        if (CollectionUtils.isEmpty(functionList)) {
            return true;
        }

        // 表中已存在的数据 资方状态是结清，并且实还总金额大于0 则不会在更新当前还款计划
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == target.getFundStatus() && Optional.ofNullable(target.getUnpaidTotalAmount()).orElse(0) == 0
                && target.getVersion() > 0) {
            return false;
        }

        return ifChangeSubPlanComponent(source, target, functionList);
    }

    /**
     * 仅校验成分， 是否未变更
     *
     * @param source
     * @param target
     * @param functionList
     * @return
     */
    public static boolean ifChangeSubPlanComponent(SubRepayPlanItemBo source, SubRepayPlanItemBo target, List<Function<SubRepayPlanItemBo, Object>> functionList) {
        if (CollectionUtils.isEmpty(functionList)) {
            return true;
        }

        for (Function function : functionList) {
            Object sourceObj = function.apply(source);
            Object targetObj = function.apply(target);
            if (sourceObj == null && targetObj == null) {
                continue;
            }
            if (sourceObj == null && targetObj != null) {
                continue;
            }
            if (sourceObj != null && targetObj == null) {
                return true;
            }

            if (!sourceObj.equals(targetObj)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 仅校验成分， 是否未变更
     *
     * @param source
     * @param target
     * @param functionList
     * @return
     */
    public static boolean ifChangeComponent(RepayPlanItemBo source, RepayPlanItemBo target, List<Function<RepayPlanItemBo, Object>> functionList) {
        if (CollectionUtils.isEmpty(functionList)) {
            return true;
        }

        for (Function function : functionList) {
            Object sourceObj = function.apply(source);
            Object targetObj = function.apply(target);
            if (sourceObj == null && targetObj == null) {
                continue;
            }
            if (sourceObj == null && targetObj != null) {
                continue;
            }
            if (sourceObj != null && targetObj == null) {
                return true;
            }

            if (!sourceObj.equals(targetObj)) {
                return true;
            }
        }
        return false;
    }

    public static boolean checkIfAllRepay(RepayPlanItemBo target) {
        // 表中已存在的数据 资方状态是结清，并且实还总金额大于0 则不会在更新当前还款计划
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == target.getFundStatus() && Optional.ofNullable(target.getUnpaidTotalAmount()).orElse(0) <= 0) {
            return false;
        }
        return true;
    }

    /**
     * 校验子借据分期是否结清
     *
     * @param target
     * @return
     */
    public static boolean subPlanCheckIfAllRepay(SubRepayPlanItemBo target) {
        // 表中已存在的数据 资方状态是结清，并且实还总金额大于0 则不会在更新当前还款计划
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == target.getFundStatus() && Optional.ofNullable(target.getUnpaidTotalAmount()).orElse(0) <= 0) {
            return false;
        }
        return true;
    }

    public static boolean dueAdjustEvent2SettleEvent(RepayPlanSnapshot repayPlanSnapshot) {
        if (ClearingChangeSceneEnum.DUE_ADJUST.getCode().equals(repayPlanSnapshot.getRsv3())) {
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanSnapshot.getExtraComponent());
            if (repayPlanSnapshot.getActualRepaidTotalAmount() == null || StringUtils.isBlank(repayPlanSnapshot.getActualLabel())
                    || StringUtils.isBlank(repayPlanSnapshot.getLastActualRepaidDate())
                    || StringUtils.isBlank(clearingExtraComponentBo.getDeductChannel())) {
                return false;
            }
            return true;
        }
        return false;
    }

    /**
     * 子借据分期快照，判断是否为信息流推送成功DUE_ADJUST事件
     *
     * @param repayPlanSnapshot
     * @return
     */
    public static boolean subDueAdjustEvent2SettleEvent(SubRepayPlanSnapshot repayPlanSnapshot) {
        if (ClearingChangeSceneEnum.DUE_ADJUST.getCode().equals(repayPlanSnapshot.getChangeScene())) {
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanSnapshot.getExtraComponent());
            if (repayPlanSnapshot.getActualRepaidTotalAmount() == null || StringUtils.isBlank(repayPlanSnapshot.getActualLabel())
                    || StringUtils.isBlank(repayPlanSnapshot.getLastActualRepaidDate())
                    || StringUtils.isBlank(clearingExtraComponentBo.getDeductChannel())) {
                return false;
            }
            return true;
        }
        return false;
    }

    public static boolean checkActualChange(RepayPlanItemBo source, RepayPlanItemBo target) {
        for (Function function : COMPARE_ACTUAL_CHANGE) {
            Object sourceObj = function.apply(source);
            Object targetObj = function.apply(target);
            if (sourceObj == null && targetObj == null) {
                continue;
            }
            if (sourceObj == null && targetObj != null) {
                continue;
            }
            if (sourceObj != null && targetObj == null) {
                return true;
            }

            if (!sourceObj.equals(targetObj)) {
                return true;
            }
        }
        return false;
    }
}
