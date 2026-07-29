package cn.caijiajia.fundcore.service.fundcore.clearing.jointloan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.ClearingSubPlanLendSuccessContext;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.distributedlock.DistributedLockService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingConfigHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanRepository;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 二清处理，子借据还款计划类
 *
 * @author 黄士民
 * @date 2025/5/13 19:32
 */
@Slf4j
@Service
public class ClearingSubRepayPlanService {

    @Autowired
    private ClearingConfigHelper clearingConfigHelper;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private SubRepayPlanRepository subRepayPlanRepository;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DistributedLockService distributedLockService;


    /**
     * 放款成功后，同步还款计划，执行LEND事件
     *
     * @param context 子分期放款成功上下文，包含放款相关的各种信息
     */
    public void clearingSubPlanLendSuccess(ClearingSubPlanLendSuccessContext context) {
        // 根据分期订单号获取包含大字段的分期订单信息
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(context.getStageOrderNo());
        // 将分期订单信息设置到上下文中
        context.setStageOrder(order);
        // 将业务日期设置到上下文中
        context.setChangeSceneTime(order.getBizDate());
        // 根据订单 ID 获取还款计划列表
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(order.getId()));
        // 将还款计划列表设置到上下文中
        context.setRepayPlans(repayPlanItemBos);
        // 生成分布式锁的键
        String lockKey = String.format(ClearingConstant.CLEARING_SYNC_SUB_PLAN_LOCK_PREFIX, order.getFund(), order.getStageOrderNo());
        // 带锁执行放款成功后的处理逻辑
        distributedLockService.executeSubRepayPlan(lockKey, () -> this.executeLendSuccessHandler(context));
    }


    /**
     * 执行放款成功后的处理逻辑
     *
     * @param context 子分期放款成功上下文，包含放款相关的各种信息
     * @return 操作状态枚举，标识操作是否成功
     */
    private StatusEnum executeLendSuccessHandler(ClearingSubPlanLendSuccessContext context) {
        // 从上下文中获取放款结果
        QuotaHandleResult lendResult = context.getLendResult();
        // 从上下文中获取分期订单信息
        StageOrder stageOrder = context.getStageOrder();
        // 将子借据信息列表转换为 Map，键为子资产 ID
        Map<String, SubLoanReceiptBo> subLoanReceiptBoMap = context.getSubLoanReceiptBoList().stream().collect(toMap(SubLoanReceiptBo::getSubAssetId, Function.identity()));

        // 获取还款宽限期
        Integer graceDay = clearingConfigHelper.getRepayGracePeriod(stageOrder.getFund(), stageOrder.getAssetId());
        // 获取当前日期字符串
        String currentDate = LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD);
        // 从上下文中获取还款计划列表
        List<RepayPlanItemBo> repayPlans = context.getRepayPlans();

        // 组装构建子项所需的信息
        BuildSubItemBo buildItemBo = BuildSubItemBo.builder()
                .orderId(stageOrder.getId())
                .assetId(stageOrder.getAssetId())
                .bank(stageOrder.getFund())
                .graceDay(graceDay)
                .currentDate(currentDate)
                .loanLifeToken(context.getLoanLifeToken())
                .loanNo(lendResult.getLoanNo())
                .build();

        // 解析分期订单扩展信息
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        // 用于存储子借据还款计划项的列表
        List<SubRepayPlanItemBo> subRepayPlanItemBos = new ArrayList<>();
        // 遍历子借据信息 Map
        for (Map.Entry<String, SubLoanReceiptBo> entry : subLoanReceiptBoMap.entrySet()) {
            SubLoanReceiptBo subLoanReceiptBo = entry.getValue();
            // 转换子资方bank
            if (subLoanReceiptBo.getSubAssetId().equals(orderExtendBo.getJointAssetId())) {
                subLoanReceiptBo.setSubFund(orderExtendBo.getJointBank());
                // 联合行是02结尾
                subLoanReceiptBo.setSubStageOrderNo(stageOrder.getStageOrderNo() + "02");
            } else {
                subLoanReceiptBo.setSubFund(orderExtendBo.getLeadBank());
                // 牵头行是01结尾
                subLoanReceiptBo.setSubStageOrderNo(stageOrder.getStageOrderNo() + "01");
            }
            // 将子借据还款计划信息转换为 Map，键为分期期数
            Map<Integer, SubLoanReceiptBo.SubLoanRepayPlan> subLoanRepayPlanMap = subLoanReceiptBo.getSubLoanRepayPlans().stream().collect(toMap(SubLoanReceiptBo.SubLoanRepayPlan::getStageNo, Function.identity()));
            // 构建子借据还款计划项并添加到列表中
            subRepayPlanItemBos.addAll(repayPlans.stream().map(buildJointItem(subLoanRepayPlanMap, subLoanReceiptBo, buildItemBo, stageOrder)).collect(Collectors.toList()));
        }

        // 保存子借据还款计划项
        subRepayPlanRepository.saveSubRepayPlan(subRepayPlanItemBos);

        return StatusEnum.SUCCESS;
    }

    /**
     * 构建联合子借据还款计划项的函数
     *
     * @param subLoanRepayPlanMap 子借据还款计划信息 Map，键为分期期数
     * @param subLoanReceiptBo    子借据信息
     * @param buildItemBo         构建子项所需的信息
     * @param stageOrder          分期订单信息
     * @return 一个函数，用于将还款计划项转换为子借据还款计划项
     */
    private Function<RepayPlanItemBo, SubRepayPlanItemBo> buildJointItem(Map<Integer, SubLoanReceiptBo.SubLoanRepayPlan> subLoanRepayPlanMap,
                                                                         SubLoanReceiptBo subLoanReceiptBo,
                                                                         BuildSubItemBo buildItemBo, StageOrder stageOrder) {
        return repayPlan -> {
            // 获取对应分期期数的子借据还款计划信息
            SubLoanReceiptBo.SubLoanRepayPlan subLoanRepayPlan = subLoanRepayPlanMap.get(repayPlan.getStageNo());
            // 构建子借据还款计划项
            SubRepayPlanItemBo itemBo = SubRepayPlanItemBo.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .masterLoanReceiptNo(buildItemBo.getLoanNo())
                    .subFund(subLoanReceiptBo.getSubFund())
                    .subStageOrderNo(subLoanReceiptBo.getSubStageOrderNo())
                    .stagePlanNo(repayPlan.getStagePlanNo())
                    .subLoanReceiptNo(subLoanReceiptBo.getSubLoanReceiptNo())
                    .fund(buildItemBo.getBank())
                    .assetId(buildItemBo.getAssetId())
                    .subAssetId(subLoanReceiptBo.getSubAssetId())
                    .stageNo(repayPlan.getStageNo())
                    .totalStage(repayPlan.getTotalStage())
                    .agreedRepayDate(subLoanRepayPlan.getRepayDate())
                    .graceDays(Optional.ofNullable(buildItemBo.getGraceDay()).orElse(0))
                    .latestRepayDate(LocalDateUtils.addDay(repayPlan.getAgreedRepayDate(), buildItemBo.getGraceDay()))
                    .hbStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .fundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .reconState(ReconResultStatus.UNRECON.toString())
                    .guaranteeModel(stageOrder.getGuaranteeModel())
                    .version(repayPlan.getVersion())
                    .build();

            // 子订单分期号
            itemBo.setSubStagePlanNo(genSubStagePlanNo(itemBo.getSubStageOrderNo(), itemBo.getTotalStage(), itemBo.getStageNo()));
            // 原始未还
            itemBo.setOrigDuePrincipal(MoneyUtil.defaultInt(subLoanRepayPlan.getPrincipal()));
            itemBo.setOrigDueInterest(MoneyUtil.defaultInt(subLoanRepayPlan.getInterest()));
            itemBo.setOrigDueFee(MoneyUtil.defaultInt(subLoanRepayPlan.getFee()));
            itemBo.setOrigDueCharge(MoneyUtil.defaultInt(subLoanRepayPlan.getWarrantyFee()));
            itemBo.setLastInterestDate(buildItemBo.getCurrentDate());
            // 计算原始未还总金额
            int totalAmount = IntegerMathUtil.add(itemBo.getOrigDuePrincipal(), itemBo.getOrigDueInterest(), itemBo.getOrigDueFee(), itemBo.getOrigDueCharge());
            itemBo.setOrigDueTotalAmount(totalAmount);

            //应还本金
            itemBo.setDuePrincipal(MoneyUtil.defaultInt(subLoanRepayPlan.getPrincipal()));
            // 应还利息
            itemBo.setDueInterest(MoneyUtil.defaultInt(subLoanRepayPlan.getInterest()));
            // 应还罚息
            itemBo.setDuePenalty(MoneyUtil.defaultInt(subLoanRepayPlan.getDamageFee()));
            // 应还违约金（逾期）
            itemBo.setDueBreachOverdue(MoneyUtil.defaultInt(subLoanRepayPlan.getOverFee()));
            // 应还违约金（提前结清）
            itemBo.setDueBreachEarlySettle(MoneyUtil.defaultInt(subLoanRepayPlan.getBreachEarlySettle()));
            // 应还手续费
            itemBo.setDueFee(MoneyUtil.defaultInt(subLoanRepayPlan.getFee()));
            // 应还保费
            itemBo.setDueCharge(MoneyUtil.defaultInt(subLoanRepayPlan.getWarrantyFee()));
            // 应还减免
            itemBo.setDueReduAmount(MoneyUtil.defaultInt(subLoanRepayPlan.getReduAmount()));

            // 汇总应还总金额
            int dueTotalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(),
                    itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest()) - itemBo.getDueReduAmount();
            itemBo.setDueTotalAmount(dueTotalAmount);

            // 未还
            itemBo.setUnpaidPrincipal(itemBo.getDuePrincipal());
            itemBo.setUnpaidInterest(itemBo.getDueInterest());
            itemBo.setUnpaidFee(itemBo.getDueFee());
            itemBo.setUnpaidCharge(itemBo.getDueCharge());
            itemBo.setUnpaidReduAmount(itemBo.getDueReduAmount());
            itemBo.setUnpaidPenalty(itemBo.getDuePenalty());
            itemBo.setUnpaidBreachEarlySettle(itemBo.getDueBreachEarlySettle());
            itemBo.setUnpaidBreachOverdue(itemBo.getDueBreachOverdue());
            itemBo.setUnpaidTotalAmount(dueTotalAmount);
            // 将额外组件信息转换为 JSON 字符串并设置到子借据还款计划项中
            itemBo.setExtraComponent(JSON.toJSONString(buildSubExtraComponent(itemBo, buildItemBo)));

            return itemBo;
        };
    }

    /**
     * 生成子借据还款计划项的 subStagePlanNo
     *
     * @param subOrderNo
     * @param stageNo
     * @return
     */
    private String genSubStagePlanNo(String subOrderNo, Integer totalStage, Integer stageNo) {
        return new StringBuilder(subOrderNo)
                .append(String.format("%02d", totalStage))
                .append(String.format("%02d", stageNo - 1))
                .toString();
    }


    /**
     * 构建子借据还款计划项的额外组件信息
     *
     * @param itemBo      子借据还款计划项信息
     * @param buildItemBo 构建子项所需的信息
     * @return 子借据还款计划项的额外组件信息对象
     */
    private ClearingExtraComponentBo buildSubExtraComponent(SubRepayPlanItemBo itemBo, BuildSubItemBo buildItemBo) {
        // 创建一个新的额外组件信息对象
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        clearingExtraComponentBo.setBizSerial(buildItemBo.getLoanLifeToken());
        return clearingExtraComponentBo;
    }

    /**
     * 构建子项所需的信息类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class BuildSubItemBo {
        private Integer orderId;
        private String assetId;
        private String bank;
        private Integer graceDay;
        private String currentDate;
        /**
         * 放款生命周期流水号
         */
        private String loanLifeToken;

        private String loanNo;
    }
}
