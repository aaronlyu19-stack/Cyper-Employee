package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductRepayTrialCheckModule;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialSceneEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_PLAN_NOT_FOUND_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_PLAN_NOT_FOUND_MSG;

/**
 * 还款场景Service
 *
 * @author liuchenglong
 * @date 2024/06/04/17:29
 */
@Service
@RequiredArgsConstructor
public class RepaySceneService {

    private final StagePlanService stagePlanService;
    private final FundConfigService fundConfigService;


    /**
     * 是否为提前结清
     *
     * @param stagePlanList 分期集合
     * @return true-提前结清，false-不是提前结清
     * @apiNote 默认最后一期提前还款为提前结清
     */
    public boolean isSettleAdvance(@NonNull List<StagePlan> stagePlanList) {
        return stagePlanService.settleAdvance(stagePlanList);
    }

    /**
     * 是否为提前还当期
     *
     * @param stagePlan 分期
     * @return true-是，false-否
     */
    public boolean isRepayAdvance(@NonNull StagePlan stagePlan) {
        return stagePlanService.isRepayAdvance(stagePlan);
    }

    /**
     * 是否为还款日还款
     *
     * @param stagePlan 分期
     * @return true-是，false-否
     */
    public boolean isRepayOnDueDate(@NonNull StagePlan stagePlan) {
        return Objects.equals(DateUtils.atZeroOfDay(stagePlan.getRepayDate()), DateUtils.atZeroOfDay(new Date()));
    }

    /**
     * 是否为提前还多期
     *
     * @param stagePlanList 分期集合
     * @return true-是，false-否
     */
    public boolean isEarlyRepayMulti(@NonNull List<StagePlan> stagePlanList) {
        if (stagePlanList.size() <= 1) {
            return false;
        }
        int totalStage = stagePlanList.get(0).getTotalStage();
        Date firstStageRepayDate = DateUtils.atZeroOfDay(stagePlanList.get(0).getRepayDate());
        int maxStageNo = stagePlanList.get(stagePlanList.size() - 1).getStageNo();
        Date now = DateUtils.atZeroOfDay(new Date());
        return now.before(firstStageRepayDate) && maxStageNo < totalStage;
    }

    /**
     * 是否为提前结清
     *
     * @param stageOrderNo 订单号
     * @param stageNoList  期数集合
     * @return true-提前结清，false-不是提前结清
     * @apiNote 默认最后一期提前还款为提前结清
     */
    public boolean isSettleAdvance(String stageOrderNo, List<Integer> stageNoList) {
        return isSettleAdvance(getStagePlanList(stageOrderNo, stageNoList));
    }

    /**
     * 是否为提前还当期
     *
     * @param stageOrderNo 订单号
     * @param stageNo      期数
     * @return true-是，false-否
     */
    public boolean isRepayAdvance(String stageOrderNo, Integer stageNo) {
        return isRepayAdvance(getStagePlan(stageOrderNo, stageNo));
    }

    /**
     * 是否为还款日还款
     *
     * @param stageOrderNo 订单号
     * @param stageNo      期数
     * @return true-是，false-否
     */
    public boolean isRepayOnDueDate(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = getStagePlan(stageOrderNo, stageNo);
        return isRepayOnDueDate(stagePlan);
    }

    /**
     * 是否为提前还多期
     *
     * @param stageOrderNo 订单号
     * @param stageNoList  期数集合
     * @return true-是，false-否
     */
    public boolean isEarlyRepayMulti(String stageOrderNo, List<Integer> stageNoList) {
        List<StagePlan> stagePlanList = getStagePlanList(stageOrderNo, stageNoList);
        return isEarlyRepayMulti(stagePlanList);
    }

    /**
     * 是否为逾期还款
     *
     * @param stagePlanList 分期集合
     * @return true-是，false-否
     */
    public boolean isOverdue(List<StagePlan> stagePlanList) {
        stagePlanList.sort(Comparator.comparingInt(StagePlan::getStageNo));
        Date firstStageRepayDate = DateUtils.atZeroOfDay(stagePlanList.get(0).getRepayDate());
        Date now = DateUtils.atZeroOfDay(new Date());
        return now.after(firstStageRepayDate);
    }

    /**
     * 是否为逾期还款（且不包含代偿或回购）
     *
     * @param stagePlanList 分期集合
     * @return true-是，false-否
     */
    public boolean isOverdueWithoutMargin(List<StagePlan> stagePlanList) {
        stagePlanList.sort(Comparator.comparingInt(StagePlan::getStageNo));
        return isOverdue(stagePlanList.get(0)) && stagePlanList.stream().noneMatch(this::isMargin);
    }

    /**
     * 是否为逾期还款
     *
     * @param stageOrderNo 订单号
     * @param stageNoList  期数集合
     * @return true-是，false-否
     */
    public boolean isOverdue(String stageOrderNo, List<Integer> stageNoList) {
        List<StagePlan> stagePlanList = getStagePlanList(stageOrderNo, stageNoList);
        return isOverdue(stagePlanList);
    }

    /**
     * 是否为逾期还款
     *
     * @param stagePlan 还款计划
     * @return true-是，false-否
     */
    public boolean isOverdue(@NonNull StagePlan stagePlan) {
        Date repayDateZeroTime = DateUtils.atZeroOfDay(stagePlan.getRepayDate());
        Date now = DateUtils.atZeroOfDay(new Date());
        return now.after(repayDateZeroTime);
    }

    /**
     * 存在逾期代偿回购前还款
     *
     * @param stageOrderNo 订单号
     * @param stageNoList  期数集合
     * @return true-是，false-否
     */
    public boolean existOverdueBeforeMargin(String stageOrderNo, List<Integer> stageNoList) {
        List<StagePlan> stagePlanList = getStagePlanList(stageOrderNo, stageNoList);
        return existOverdueBeforeMargin(stagePlanList);
    }

    /**
     * 存在逾期代偿回购前还款
     *
     * @param stagePlanList 分期集合
     * @return true-是，false-否
     */
    public boolean existOverdueBeforeMargin(@NonNull List<StagePlan> stagePlanList) {
        return stagePlanList.stream().anyMatch(this::isOverdueBeforeMargin);
    }

    /**
     * 存在逾期代偿回购前还款
     *
     * @param stagePlan 还款计划
     * @return true-是，false-否
     */
    public boolean isOverdueBeforeMargin(@NonNull StagePlan stagePlan) {
        return isOverdue(stagePlan)
                && !isMargin(stagePlan);
    }

    /**
     * 是否为逾期代偿回购前还款
     *
     * @param stageOrderNo 订单号
     * @param stageNo      期数
     * @return true-是，false-否
     */
    public boolean isOverdueBeforeMargin(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = getStagePlan(stageOrderNo, stageNo);
        return isOverdueBeforeMargin(stagePlan);
    }

    /**
     * 是否为逾期代偿回购后还款
     *
     * @param stagePlan 还款计划
     * @return true-是，false-否
     */
    public boolean isOverdueAfterMargin(@NonNull StagePlan stagePlan) {
        return isOverdue(stagePlan)
                && isMargin(stagePlan);
    }

    /**
     * 是否为逾期代偿回购后还款
     *
     * @param stageOrderNo 订单号
     * @param stageNo      期数
     * @return true-是，false-否
     */
    public boolean isOverdueAfterMargin(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = getStagePlan(stageOrderNo, stageNo);
        return isOverdueAfterMargin(stagePlan);
    }


    /**
     * 存在逾期代偿回购后还款
     *
     * @param stagePlanList 分期集合
     * @return true-是，false-否
     */
    public boolean existOverdueAfterMargin(@NonNull List<StagePlan> stagePlanList) {
        return stagePlanList.stream().anyMatch(this::isOverdueAfterMargin);
    }


    /**
     * 存在逾期代偿回购后还款
     *
     * @param stageOrderNo 订单号
     * @return true-是，false-否
     */
    public boolean existOverdueAfterMargin(String stageOrderNo, List<Integer> stageNoList) {
        List<StagePlan> stagePlanList = getStagePlanList(stageOrderNo, stageNoList);
        return existOverdueAfterMargin(stagePlanList);
    }

    /**
     * 是否存在代偿或回购
     *
     * @param stagePlanList 分期计划
     * @return true-存在，false-不存在
     */
    public boolean existMargin(@NonNull List<StagePlan> stagePlanList) {
        return stagePlanList.stream().anyMatch(this::isMargin);
    }

    /**
     * 是否满足代偿或回购
     *
     * @param stageOrderNo 订单号
     * @param stageNo      期数
     * @return true-是，false-否
     */
    public boolean isMargin(@NonNull String stageOrderNo, @NonNull Integer stageNo) {
        return isMargin(getStagePlan(stageOrderNo, stageNo));
    }

    /**
     * 是否满足代偿或回购
     *
     * @param stagePlan 分期计划
     * @return true-是，false-否
     */
    public boolean isMargin(@NonNull StagePlan stagePlan) {
        return Objects.equals(stagePlan.getIsMargin(), Boolean.TRUE);
    }

    /**
     * 判断还款时间是否满足代偿
     *
     * @param bank      资方编码
     * @param assetId   资金包编码
     * @param repayDate 还款日
     * @return true-是，false-否
     */
    public boolean isCompensationByDate(@NonNull String bank, @NonNull String assetId, @NonNull Date repayDate) {
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(bank, assetId);
        CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule = Optional.ofNullable(fundConfigFundRepayRule)
                .map(FundConfigFundRepayRule::getCompensatoryRepurchaseRuleModule)
                .orElse(null);
        if (Objects.isNull(compensatoryRepurchaseRuleModule)) {
            return false;
        }
        Boolean supportCompensation = compensatoryRepurchaseRuleModule.getSupportCompensation();
        Integer compensatoryDays = compensatoryRepurchaseRuleModule.getCompensatoryDays();
        if (!Objects.equals(supportCompensation, Boolean.TRUE) || Objects.isNull(compensatoryDays)) {
            return false;
        }
        Date theZeroTimeAtCompensatoryStart = DateUtils.atZeroOfDay(DateUtils.addDay(repayDate, compensatoryDays));
        Date currentDayZeroTime = DateUtils.atZeroOfDay(new Date());
        return currentDayZeroTime.compareTo(theZeroTimeAtCompensatoryStart) >= 0;
    }

    /**
     * 获取资金配置中心配置的试算场景
     *
     * @param bank    资方编码
     * @param assetId 资金包编码
     * @return 资金配置中心配置的试算场景
     */
    public List<RepayTrialSceneEnum> getRepayTrialScenes(String bank, String assetId) {
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(bank, assetId);
        List<String> repayTrialScenes = Optional.ofNullable(fundConfigFundRepayRule)
                .map(FundConfigFundRepayRule::getFundDeductRepayTrialCheckModule)
                .map(FundDeductRepayTrialCheckModule::getRepayTrialScenes)
                .orElse(null);
        if (CollectionUtils.isEmpty(repayTrialScenes)) {
            throw CommonExceptionFactory.notfoundConfigException;
        }
        return repayTrialScenes.stream()
                .map(RepayTrialSceneEnum::valueOf).collect(Collectors.toList());
    }

    /**
     * 是否支持提前还当期调用试算
     *
     * @param bank    资方编码
     * @param assetId 资金包编码
     * @return true-支持，false-不支持
     */
    public boolean supportRepayAdvanceInvoke(String bank, String assetId) {
        return getRepayTrialScenes(bank, assetId).contains(RepayTrialSceneEnum.REPAY_ADVANCE);
    }

    /**
     * 是否支持账单日还款调用试算
     *
     * @param bank    资方编码
     * @param assetId 资金包编码
     * @return true-支持，false-不支持
     */
    public boolean supportRepayOnBillingDateInvoke(String bank, String assetId) {
        return getRepayTrialScenes(bank, assetId).contains(RepayTrialSceneEnum.REPAY_ON_BILLING_DATE);
    }


    /**
     * 是否支持账单日还款调用试算
     *
     * @param bank    资方编码
     * @param assetId 资金包编码
     * @return true-支持，false-不支持
     */
    public boolean supportOverdueRepayInvoke(String bank, String assetId) {
        return getRepayTrialScenes(bank, assetId).contains(RepayTrialSceneEnum.OVERDUE_REPAY);
    }

    private List<StagePlan> getStagePlanList(String stageOrderNo, List<Integer> stageNoList) {
        if (CollectionUtils.isEmpty(stageNoList)) {
            throw new CjjClientException(REPAY_PLAN_NOT_FOUND_CODE, REPAY_PLAN_NOT_FOUND_MSG);
        }
        List<StagePlan> stagePlanList = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, stageOrderNo);
        if (CollectionUtils.isEmpty(stagePlanList)) {
            throw new CjjClientException(REPAY_PLAN_NOT_FOUND_CODE, REPAY_PLAN_NOT_FOUND_MSG);
        }
        return stagePlanList;
    }


    private StagePlan getStagePlan(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjClientException(REPAY_PLAN_NOT_FOUND_CODE, REPAY_PLAN_NOT_FOUND_MSG);
        }
        return stagePlan;
    }
}
