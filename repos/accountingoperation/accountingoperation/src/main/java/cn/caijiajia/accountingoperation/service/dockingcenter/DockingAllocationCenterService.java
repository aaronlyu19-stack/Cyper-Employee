package cn.caijiajia.accountingoperation.service.dockingcenter;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayLimitMsg;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * date 2019/10/9
 * time 下午6:39
 *
 * @author lilongsheng
 */

@Service
@Slf4j
public class DockingAllocationCenterService {
    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private Configs configs;

    public void dockingRepayRule(Integer targetAmount, ManualDeductionInput manualDeductionInput) {
        log.info("『校验1』targetAmount:{},manualDeductionInput:{}", targetAmount, JSONObject.toJSON(manualDeductionInput));
        // 非海尔订单用分期表的leftamount做判断
        List<String> stagePlanNoList = getStagePLanNos(manualDeductionInput);
        String orderNo = manualDeductionInput.getOrderNo();
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder().orderNo(Lists.newArrayList(orderNo)).includePlan(true).build());
        Map<String, RepayRule> repayRuleMap = configs.getRepayRule();
        String bank;
        String assetId;

        if (!Objects.isNull(stageOrdersResp) && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            List<OrdersInfo.PlanInfo> allPlans = ordersInfo.getPlanInfoList();
            List<OrdersInfo.PlanInfo> targetPlanInfos = allPlans.stream().filter(v -> stagePlanNoList.contains(v.getStagePlanNo())).collect(Collectors.toList());
            Integer stage = ordersInfo.getStage();
            bank = ordersInfo.getBank();
            assetId = ordersInfo.getAssetId();

            if (StringUtils.isAnyBlank(bank, assetId)) {
                throw new CjjClientException(12001, "bank和assetID均不能为空，请核对");
            }
            RepayRule repayRule = repayRuleMap.get(bank + "-" + assetId);
            if (Objects.isNull(repayRule)) {
                log.info("资金配置中心还款规则为空，bank:{},assetId:{}", bank, assetId);
                return;
            }
            RepayLimitMsg repayLimitMsg = repayRule.getRepayLimitMsg();
            DateTime dateTime = new DateTime().withTimeAtStartOfDay();

            // 规则14：该订单放款日x日内不得还款；对应对客message
            // 如果为负数（表示所有时间内都可以还款）
            checkRepayLimitMsg(ordersInfo, repayLimitMsg, dateTime);

            List<OrdersInfo.PlanInfo> lastPlans = allPlans.stream().filter(v -> stage.intValue() == v.getStageNo()).collect(Collectors.toList());
            List<OrdersInfo.PlanInfo> lendingPlanInfos = targetPlanInfos.stream().filter(v -> StringUtils.equals(v.getLendStatus(), StagePlanStatusEnum.LENDING.name())).collect(Collectors.toList());

            checkStagePlanStatus(orderNo, targetPlanInfos, lendingPlanInfos);
            List<OrdersInfo.PlanInfo> exceedPlans = lendingPlanInfos.stream().filter(v -> v.getExceedStatus().equals("M0")).collect(Collectors.toList());
            Integer settleAmouont = null;
            if (Objects.isNull(targetAmount) || targetAmount == 0) {
                targetAmount = lendingPlanInfos.stream().mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum();
                // 非海尔订单判断结清的金额
                settleAmouont = allPlans.stream().filter(v -> StringUtils.equals(v.getLendStatus(), StagePlanStatusEnum.LENDING.name())).mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum();
            }
            Integer deductAmount = manualDeductionInput.getDeductAmount();
            log.info("『校验2』targetAmount:{},lendingPlanInfos:{}", targetAmount, JSONObject.toJSON(lendingPlanInfos));

            // 规则15:逾期前，支持修改金额后提交（部分扣款）
            if (lendingPlanInfos.size() == exceedPlans.size()) {
                checkPartialRepaymentEarlyRepay(targetAmount, repayRule, deductAmount);

            } else {

                // 规则16:逾期后，支持修改金额后提交（部分扣款）
                checkPartialRepaymentExpireRepay(targetAmount, repayRule, deductAmount);
            }

            if (stagePlanNoList.size() == 1) {

                Integer limitDays = repayRule.getEarlyRepayLimitDays();
                Date repaymentDate = targetPlanInfos.get(0).getRepaymentDate();
                DateTime repayDate = new DateTime(repaymentDate);

                /**
                 * 规则13：当期plan-单期提前提交，时间限制
                 * // 如果为负数（表示所有时间内都可以还款）
                 * 如果勾选分期的扣款日满足条件（到期日-X)<=扣款日<=到期日，则通过 否则报错
                 */
                checkEarlyRepayLimitDays(dateTime, limitDays, repayDate);

                // 单期且是最后一期
                if (StringUtils.equals(stagePlanNoList.get(0), lastPlans.get(0).getStagePlanNo())) {

                    // 规则1：最后一期的提前结清（需要判断结清）
                    if (dateTime.isBefore(repayDate)) {
                        checkClearEarlyOnlyLastPlan(targetAmount, repayRule, deductAmount);
                    }
                    // 规则2：最后一期的逾期还款（不需要判断金额）
                    else if (dateTime.isAfter(repayDate)) {
                        checkClearExceedOnlyLastPlan(repayRule);

                        // 规则3：最后一期的当期还款（不需要判断金额）
                    } else if (dateTime.isEqual(repayDate) && repayRule.getClearExpireOnlyLastPlan()) {
                        throw new CjjClientException(12001, "最后一期的当期还款，不允许");
                    }
                }
                // 单期非最后一期
                else {
                    // 规则4：当期plan-单期提前提交
                    if (dateTime.isBefore(repayDate) && repayRule.getEarlyRepay()) {
                        throw new CjjClientException(12001, "当期plan-单期提前提交，不允许");
                    }
                    // 规则5：逾期plan-单期提交
                    else if (dateTime.isAfter(repayDate) && repayRule.getExceedRepay()) {
                        throw new CjjClientException(12001, "逾期plan-单期提交，不允许");
                    }

                    // 规则6：当期到期plan-单期提交
                    else if (dateTime.isEqual(repayDate) && repayRule.getExpireRepay()) {
                        throw new CjjClientException(12001, "当期到期plan-单期提交，不允许");
                    }
                }
            }
            // 多期
            else {
                if (settleAmouont != null) {
                    // 非海尔订单判断结清金额
                    targetAmount = settleAmouont;
                }
                if (targetAmount.intValue() == deductAmount) {
                    // 规则7：只包含逾期的结清
                    if (exceedPlans.size() == 0 && repayRule.getClearOnlyContainExceed()) {
                        throw new CjjClientException(12001, "只包含逾期的结清，不允许");
                    }
                    // 规则8：不包含逾期的结清
                    else if (exceedPlans.size() == lendingPlanInfos.size() && repayRule.getClearNotContainExceed()) {
                        throw new CjjClientException(12001, "不包含逾期的结清，不允许");
                    }
                    // 规则9：包含逾期的结清
                    else if (exceedPlans.size() != lendingPlanInfos.size() && repayRule.getClearContainExceed()) {
                        throw new CjjClientException(12001, "包含逾期的结清，不允许");
                    }
                } else {
                    // 规则10：只包含逾期的多期plan提交
                    if (exceedPlans.size() == 0 && repayRule.getClearOnlyContainExceed()) {
                        throw new CjjClientException(12001, "只包含逾期的多期plan提交，不允许");
                    }
                    // 规则11：不包含逾期的多期plan提交
                    else if (exceedPlans.size() == lendingPlanInfos.size() && repayRule.getClearNotContainExceed()) {
                        throw new CjjClientException(12001, "不包含逾期的多期plan提交，不允许");
                    }
                    // 规则12：包含逾期、提前的多期plan提交
                    else if (exceedPlans.size() != 0 && exceedPlans.size() != lendingPlanInfos.size()
                            && repayRule.getClearContainExceed()) {
                        throw new CjjClientException(12001, "包含逾期、提前的多期plan提交，不允许");
                    }
                }
            }


        } else {
            log.warn("根据订单号[{}]查找不到对应的订单信息", orderNo);
            throw new CjjClientException(12001, "根据订单号查找不到对应的订单信息，请核对");
        }
    }

    private void checkStagePlanStatus(String orderNo, List<OrdersInfo.PlanInfo> targetPlanInfos, List<OrdersInfo.PlanInfo> lendingPlanInfos) {
        if (CollectionUtils.isEmpty(lendingPlanInfos) || lendingPlanInfos.size() != targetPlanInfos.size()) {
            log.warn("请核对分期状态，订单号:{}", orderNo);
            throw new CjjClientException(12001, "请核对分期状态");
        }
    }

    private void checkClearExceedOnlyLastPlan(RepayRule repayRule) {
        if (repayRule.getClearExceedOnlyLastPlan()) {
            throw new CjjClientException(12001, "最后一期的逾期还款，不允许");
        }
    }

    private void checkClearEarlyOnlyLastPlan(Integer targetAmount, RepayRule repayRule, Integer deductAmount) {
        if (deductAmount == targetAmount.intValue()
                && repayRule.getClearEarlyOnlyLastPlan()) {
            throw new CjjClientException(12001, "最后一期的提前结清，不允许");
        }
    }

    private void checkEarlyRepayLimitDays(DateTime dateTime, Integer limitDays, DateTime repayDate) {
        if (!Objects.isNull(limitDays)) {
            if (limitDays >= 0) {
                DateTime startDate = repayDate.minusDays(limitDays);
                if (repayDate.isAfter(dateTime)
                        && !(dateTime.isBefore(repayDate.plusDays(1)) && (dateTime.isAfter(startDate.minusDays(1))))) {
                    throw new CjjClientException(12001, "当期plan-单期提前提交，时间限制，请核对");
                }
            }
        }
    }

    private void checkPartialRepaymentExpireRepay(Integer targetAmount, RepayRule repayRule, Integer deductAmount) {
        if (deductAmount < targetAmount && repayRule.getPartialRepaymentExpireRepay()) {
            throw new CjjClientException(12001, "逾期后，支持修改金额后提交（部分扣款），不支持");
        }
    }

    private void checkPartialRepaymentEarlyRepay(Integer targetAmount, RepayRule repayRule, Integer deductAmount) {
        if (deductAmount < targetAmount && repayRule.getPartialRepaymentEarlyRepay()) {
            throw new CjjClientException(12001, "逾期前，支持修改金额后提交（部分扣款），不支持");
        }
    }

    private void checkRepayLimitMsg(OrdersInfo ordersInfo, RepayLimitMsg repayLimitMsg, DateTime dateTime) {
        if (!Objects.isNull(repayLimitMsg)) {
            Integer limitDays = repayLimitMsg.getLimitDays();
            if (!Objects.isNull(limitDays)) {
                if (limitDays >= 0) {
                    DateTime interestDate = new DateTime(ordersInfo.getFirstInterestDate()).withTimeAtStartOfDay();
                    if (dateTime.isBefore(interestDate.plusDays(limitDays).plusDays(1)) && dateTime.isAfter(interestDate.minusDays(1))) {
                        throw new CjjClientException(12001, repayLimitMsg.getMessage());
                    }
                }
            }
        }
    }

    private List<String> getStagePLanNos(ManualDeductionInput manualDeductionInput) {
        List<String> stagePlanNoList = manualDeductionInput.getStagePlanNoList();
        if (CollectionUtils.isEmpty(stagePlanNoList)) {
            throw new CjjClientException(12001, "请校验分期");
        }
        return stagePlanNoList;
    }
}
