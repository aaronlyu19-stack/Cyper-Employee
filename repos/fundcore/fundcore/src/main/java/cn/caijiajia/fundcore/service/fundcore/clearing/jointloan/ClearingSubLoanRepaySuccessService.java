package cn.caijiajia.fundcore.service.fundcore.clearing.jointloan;

import cn.caijiajia.accountsettlement.common.constant.DeductChannelEnum;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.TransLogCondition;
import cn.caijiajia.fundcore.bo.clearing.jointloan.ClearingSubLoanRepaySuccessContext;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanRepayTrialBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.distributedlock.DistributedLockService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptRepository;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanRepository;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * 联合贷子借据二清还款成功服务类，负责处理联合贷子借据二清还款成功后的相关逻辑
 *
 * @author 黄士民
 * @date 2025/6/1 19:52
 */
@Slf4j
@Service
public class ClearingSubLoanRepaySuccessService {

    @Autowired
    private SubRepayPlanService subRepayPlanService;
    @Autowired
    private SubRepayPlanRepository subRepayPlanRepository;
    @Autowired
    private DistributedLockService distributedLockService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private SubLoanReceiptRepository subLoanReceiptRepository;
    /**
     * 处理联合贷子借据二清还款成功的逻辑
     *
     * @param repaySuccessContext 联合贷子借据二清还款成功上下文
     */
    public void clearingSubLoanRepaySuccess(ClearingSubLoanRepaySuccessContext repaySuccessContext) {
        // 从上下文中获取还款交易业务对象
        RepayTransBo repayTransBo = repaySuccessContext.getRepayTransBo();
        // 获取资方信息
        String bank = repayTransBo.getBank();
        // 获取订单编号
        String orderNo = repayTransBo.getOrderNo();
        // 生成分布式锁的键，用于保证同一订单的还款处理逻辑不会并发执行
        String lockKey = String.format(ClearingConstant.CLEARING_SYNC_SUB_PLAN_LOCK_PREFIX, bank, orderNo);
        // 带锁执行放款成功后的处理逻辑
        distributedLockService.executeSubRepayPlan(lockKey, () -> this.executeRepaySuccessHandler(repaySuccessContext));
    }

    /**
     * 执行还款成功后的处理逻辑
     *
     * @param repaySuccessContext 联合贷子借据二清还款成功上下文
     * @return 处理状态枚举
     */
    private StatusEnum executeRepaySuccessHandler(ClearingSubLoanRepaySuccessContext repaySuccessContext) {
        // 从上下文中获取还款交易业务对象
        RepayTransBo repayTransBo = repaySuccessContext.getRepayTransBo();
        // 获取还款请求对象
        RepayReq repayReq = repayTransBo.getRepayReq();

        // 根据订单编号获取分期订单信息，包含大字段数据
        StageOrder stageOrder = repaySuccessContext.getStageOrder();
        // 从分期订单的响应信息中解析放款过程参数
        LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        // 获取交易日志信息
        TransLog transLog = getTransLog(repayTransBo);
        // 获取本次还款的期数列表
        List<Integer> repayStageList = getCurrentRepayStageList(repayTransBo);
        // 根据分期订单编号和资方信息查询子还款计划列表
        List<SubRepayPlanItemBo> subRepayPlans = subRepayPlanService.querySubRepayPlanByOrderNo(stageOrder.getStageOrderNo(), stageOrder.getFund());
        // 根据分期订单ID查询还款计划列表
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
        // 将还款计划列表转换为以期数为键的 Map
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(toMap(RepayPlanItemBo::getStageNo, Function.identity()));

        // 将子还款计划列表转换为以子借据编号和期数组合为键的 Map
        Map<String, SubRepayPlanItemBo> subRepayPlanItemBoMap = subRepayPlans.stream().collect(toMap(p -> subLoanNoAndStageKey(p.getSubLoanReceiptNo(), p.getStageNo()), Function.identity()));

        // 创建用于构建子还款计划项的对象
        BuildSubItemBo buildItemBo = new BuildSubItemBo();
        // 设置分期订单信息
        buildItemBo.setStageOrder(stageOrder);
        // 设置扣款渠道信息
        buildItemBo.setDeductChannel(transLog == null ? null : transLog.getDeductChannel());
        // 设置还款交易业务对象
        buildItemBo.setRepayTransBo(repayTransBo);
        // 设置本次还款的期数列表
        buildItemBo.setRStageList(repayStageList);
        // 设置子还款计划项 Map
        buildItemBo.setSubRepayPlanItemBoMap(subRepayPlanItemBoMap);
        // 设置还款计划项 Map
        buildItemBo.setRepayPlanItemBoMap(repayPlanItemBoMap);
        // 设置放款过程参数
        buildItemBo.setLendProcessParam(lendProcessParam);

        // 如果还款试算响应不为空
        if (repayTransBo.getRepayTrialResp() != null) {
            // 获取联合贷子借据还款试算列表
            List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList = repayTransBo.getRepayTrialResp().getJointLoanSubLoanRepayTrialList();
            Map<String, SubLoanRepayTrialBo> subLoanTrialBo = jointLoanSubLoanRepayTrialList.stream().collect(toMap(SubLoanRepayTrialBo::getSubLoanReceiptNo, Function.identity()));
            buildItemBo.setSubLoanTrialBo(subLoanTrialBo);
        }
        // 待定是否接口更新实还
//        RepayPlanStoreResult repayPlanStoreResult = fetchLeadBankRepayPlan(lendProcessParam, stageOrder);

        // 用于存储需要更新的子还款计划项列表
        List<SubRepayPlanItemBo> updateSubRepayPlanItemList = new ArrayList<>();
        // 将子还款计划按子资产ID分组
        Map<String, List<SubRepayPlanItemBo>> stringListMap = subRepayPlans.stream().collect(groupingBy(SubRepayPlanItemBo::getSubAssetId));
        // 遍历分组后的子还款计划
        for (Map.Entry<String, List<SubRepayPlanItemBo>> listEntry : stringListMap.entrySet()) {
            // 获取当前子资产ID对应的子还款计划列表
            List<SubRepayPlanItemBo> subRepayPlanList = listEntry.getValue();
            // 过滤出本次还款涉及的子还款计划项，并构建更新后的子还款计划项添加到列表中
            updateSubRepayPlanItemList.addAll(subRepayPlanList.stream().filter(subRepayPlan -> repayStageList.contains(subRepayPlan.getStageNo()))
                    .map(buildRepayItem(buildItemBo)).collect(Collectors.toList()));
        }

        // 检测未变更的还款计划并剔除
        if (repayReq == null) {
            updateSubRepayPlanItemList = checkUnChangeRepayPlan(updateSubRepayPlanItemList, subRepayPlanItemBoMap, buildItemBo.getRStageList());
        }
        // 如果没有需要更新的子还款计划项，记录日志并返回成功状态
        if (CollectionUtils.isEmpty(updateSubRepayPlanItemList)) {
            log.warn("二清还款成功未发现成分变动,{}", JSON.toJSONString(repaySuccessContext));
            return StatusEnum.SUCCESS;
        }

        // 更新子还款计划
        subRepayPlanRepository.updateSubRepayPlanDueAdjust(updateSubRepayPlanItemList, subRepayPlanItemBoMap);

        // 返回处理成功状态
        return StatusEnum.SUCCESS;
    }

    /**
     * 检测并剔除未变更的还款计划项
     *
     * @param updateSubRepayPlanItemList 需要更新的子还款计划项列表
     * @param subRepayPlanItemBoMap      子还款计划项 Map
     * @param rStageList                 本次还款的期数列表
     * @return 过滤后的子还款计划项列表
     */
    private List<SubRepayPlanItemBo> checkUnChangeRepayPlan(List<SubRepayPlanItemBo> updateSubRepayPlanItemList, Map<String, SubRepayPlanItemBo> subRepayPlanItemBoMap, List<Integer> rStageList) {
        return updateSubRepayPlanItemList.stream()
                // 过滤出有变更或者在本次还款期数列表中的子还款计划项
                .filter(repayPlanItemBo ->
                        ClearingCompareHelper.checkIfChangeSubRepayPlan(repayPlanItemBo, subRepayPlanItemBoMap.get(subLoanNoAndStageKey(repayPlanItemBo.getSubLoanReceiptNo(), repayPlanItemBo.getStageNo())), ClearingCompareHelper.SUB_COMPARE_REPAY_SUCCESS)
                                || (Optional.ofNullable(rStageList).orElse(Lists.newArrayList()).contains(repayPlanItemBo.getStageNo())))
                // 过滤出子还款计划项全部已还款的子还款计划项
                .filter(repayPlanItemBo -> ClearingCompareHelper.subPlanCheckIfAllRepay(subRepayPlanItemBoMap.get(subLoanNoAndStageKey(repayPlanItemBo.getSubLoanReceiptNo(), repayPlanItemBo.getStageNo()))))
                .collect(Collectors.toList());
    }

    /**
     * 生成子借据编号和期数组合的键
     *
     * @param subLoanNo 子借据编号
     * @param stageNo   期数
     * @return 组合后的键
     */
    private String subLoanNoAndStageKey(String subLoanNo, Integer stageNo) {
        return subLoanNo + "_" + stageNo;
    }

    /**
     * 构建用于更新子还款计划项的函数
     *
     * @param buildItemBo 用于构建子还款计划项的对象
     * @return 转换函数，将原始子还款计划项转换为更新后的子还款计划项
     */
    private Function<SubRepayPlanItemBo, SubRepayPlanItemBo> buildRepayItem(BuildSubItemBo buildItemBo) {
        return localItem -> {
            // 获取子还款计划项 Map
            Map<String, SubRepayPlanItemBo> repayPlanItemBoMap = buildItemBo.getSubRepayPlanItemBoMap();
            // 根据子借据编号和期数获取原始子还款计划项
            SubRepayPlanItemBo localItemBo = repayPlanItemBoMap.get(subLoanNoAndStageKey(localItem.getSubLoanReceiptNo(), localItem.getStageNo()));
            // 创建新的子还款计划项对象
            SubRepayPlanItemBo updateItemBo = new SubRepayPlanItemBo();
            // 将原始子还款计划项的属性复制到新对象中
            BeanUtils.copyProperties(localItemBo, updateItemBo);
            // 构建还款成功引起的数据变更
            buildRepayUpdate(updateItemBo, localItem, buildItemBo);

            return updateItemBo;
        };
    }

    /**
     * 构建还款成功引起的子还款计划项数据变更
     *
     * @param itemBo      需要更新的子还款计划项
     * @param localItem   原始子还款计划项
     * @param buildItemBo 用于构建子还款计划项的对象
     */
    private void buildRepayUpdate(SubRepayPlanItemBo itemBo, SubRepayPlanItemBo localItem, BuildSubItemBo buildItemBo) {
        // 根据期数从还款计划项 Map 中获取对应的还款计划项
        RepayPlanItemBo repayPlanItemBo = buildItemBo.getRepayPlanItemBoMap().get(localItem.getStageNo());
        // 更新子还款计划项的还款状态
        itemBo.setHbStatus(repayPlanItemBo.getHbStatus());
        // 更新子还款计划项的资金状态
        itemBo.setFundStatus(repayPlanItemBo.getFundStatus());
        // 更新子还款计划项的还款时间
        itemBo.setHbRepaidTime(repayPlanItemBo.getHbRepaidTime());
        // 更新子还款计划项的资金还款时间
        itemBo.setFundRepaidTime(repayPlanItemBo.getFundRepaidTime());
        // 更新子还款计划项的最后罚息日期
        itemBo.setLastPenaltyDate(repayPlanItemBo.getLastPenaltyDate());
        // 更新子还款计划项的对账状态
        itemBo.setReconState(repayPlanItemBo.getReconState());
        // 更新子还款计划项的还款方式
        itemBo.setRepayMode(repayPlanItemBo.getRepayMode());
        // 更新子还款计划项的提前还款状态
        itemBo.setAheadStatus(repayPlanItemBo.getAheadStatus());
        // 更新子还款计划项的额外组件信息
        itemBo.setExtraComponent(buildSubExtraComponent(itemBo, localItem, buildItemBo));
    }

    /**
     * 构建子还款计划项的额外组件信息
     *
     * @param itemBo      子还款计划项
     * @param localItem   原始子还款计划项
     * @param buildItemBo 用于构建子还款计划项的对象
     * @return 额外组件信息的 JSON 字符串
     */
    private String buildSubExtraComponent(SubRepayPlanItemBo itemBo, SubRepayPlanItemBo localItem, BuildSubItemBo buildItemBo) {
        // 从子还款计划项的额外组件信息中解析出二清额外组件对象
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        // 获取牵头行的子资方信息
        String leadBank = buildItemBo.getLendProcessParam().getLeadBankBo().getSubFund();
        boolean fundDeduct = leadBank.equals(buildItemBo.getDeductChannel());
        // 存在扣款渠道，且未设置过扣款渠道
        if (StringUtils.isNotBlank(buildItemBo.getDeductChannel()) && StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
            // 联合贷扣款渠道设置为小贷
            clearingExtraComponentBo.setDeductChannel(fundDeduct ? leadBank : RepayChannelEnum.PAYMENT.name());
        }

        //  payment扣款流水号，资方文件需要
        if (buildItemBo.getRepayTransBo() != null && buildItemBo.getRepayTransBo().getRepayResult() != null) {
            String settlementSerial = buildItemBo.getRepayTransBo().getRepayResult().getSettlementSerial();
            clearingExtraComponentBo.setSettlementSerial(settlementSerial);
        }

        // 获取本次更新最小的期数
        Integer minStage = Optional.ofNullable(buildItemBo.getRStageList() == null ? null : Collections.min(buildItemBo.getRStageList())).orElse(itemBo.getStageNo());
        // 获取还款交易业务对象
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        // 如果还款交易业务对象为空或者当前期数不是最小期数，直接返回额外组件信息的 JSON 字符串
        if (repayTransBo == null || itemBo.getStageNo().intValue() != minStage.intValue()) {
            clearingExtraComponentBo.setActualAmount(localItem.getOrigDuePrincipal());
            return JSON.toJSONString(clearingExtraComponentBo);
        }

        // 如果还款试算响应不为空 非线上扣款无需落 资方扣款才处理
        if (buildItemBo.getSubLoanTrialBo() != null
                && buildItemBo.getSubLoanTrialBo().containsKey(localItem.getSubLoanReceiptNo()) && fundDeduct) {
            SubLoanRepayTrialBo subLoanRepayTrialBo = buildItemBo.getSubLoanTrialBo().get(localItem.getSubLoanReceiptNo());
            // 子借据实际扣款金额
            Integer actualAmount = 0;
            //  如果试算返回无本金，则不计算actualAmount
            if (subLoanRepayTrialBo.getPrincipal() != null) {
                actualAmount = IntegerMathUtil.add(localItem.getOrigDuePrincipal(), subLoanRepayTrialBo.getTrialAmount().intValue() - subLoanRepayTrialBo.getPrincipal().intValue());
            }

            clearingExtraComponentBo.setActualAmount(actualAmount);
            clearingExtraComponentBo.setBankAmount(subLoanRepayTrialBo.getTrialAmount().intValue());
            clearingExtraComponentBo.setRepaidBankAmount(subLoanRepayTrialBo.getTrialAmount().intValue());
        }

        // 返回额外组件信息的 JSON 字符串
        return JSON.toJSONString(clearingExtraComponentBo);
    }

    /**
     * 获取牵头行的还款计划
     *
     * @param lendProcessParam 放款过程参数
     * @param stageOrder       分期订单信息
     * @return 还款计划存储结果
     */
    private RepayPlanStoreResult fetchLeadBankRepayPlan(LendProcessParam lendProcessParam, StageOrder stageOrder) {
        // 获取牵头行的子借据信息
        SubLoanReceiptBo leadBankBo = lendProcessParam.getLeadBankBo();
        // 调用联合贷服务查询联合贷还款计划
        RepayPlanStoreResult repayPlanStoreResult = jointLoanService.queryJointLoanRepayPlan(leadBankBo.getSubFund(), leadBankBo.getCreditNo(), stageOrder.getLoanReceiptNo(), stageOrder.getTransSerial(), stageOrder);
        // 如果还款计划存储结果为空，此处留空
        if (repayPlanStoreResult == null) {

        }
        // 返回 null
        return null;
    }

    /**
     * 获取本次还款的期数集
     *
     * @param repayTransBo 还款交易业务对象
     * @return 本次还款的期数列表
     */
    protected List<Integer> getCurrentRepayStageList(RepayTransBo repayTransBo) {
        // 从还款交易业务对象中获取还款请求对象
        RepayReq repayReq = repayTransBo == null ? null : repayTransBo.getRepayReq();
        // 如果还款请求对象为空，返回 null
        if (repayReq == null) {
            return null;
        }

        // 获取还款请求的业务流水号
        String bizSerial = repayReq.getBizSerial();
        // 根据业务流水号查询交易日志
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        // 如果交易日志为空，返回 null
        if (transLog == null) {
            return null;
        }
        // 用于存储本次还款的期数列表
        List<Integer> stageList = new ArrayList<>();

        // 如果交易日志中开始期数或结束期数为空
        if (transLog.getBeginStage() == null || transLog.getEndStage() == null) {
            // 获取还款请求中的分期计划列表
            List<RepayReq.StagePlanBo> stagePlans = repayReq.getStagePlans();
            // 如果分期计划列表为空，返回 null
            if (org.apache.commons.collections.CollectionUtils.isEmpty(stagePlans)) {
                return null;
            }
            // 将分期计划中的期数提取出来存储到列表中
            stageList = stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
            return stageList;
        }

        // 获取交易日志中的开始期数
        int beginStage = transLog.getBeginStage();
        // 获取交易日志中的结束期数
        int endStage = transLog.getEndStage();
        // 从开始期数开始遍历
        int i = beginStage;
        while (true) {
            // 将当前期数添加到列表中
            stageList.add(i);
            // 期数加 1
            ++i;
            // 如果当前期数大于结束期数，跳出循环
            if (i > endStage) {
                break;
            }
        }
        // 返回本次还款的期数列表
        return stageList;
    }

    /**
     * 获取交易日志信息
     *
     * @param repayTransBo 还款交易业务对象
     * @return 交易日志信息
     */
    private TransLog getTransLog(RepayTransBo repayTransBo) {
        // 根据业务流水号查询不包含大字段的交易日志
        TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(repayTransBo.getBizSerial());
        // 定义需要的交易类型列表
        List<String> transTypes = Arrays.asList(TransType.INCOME.name(), TransType.REPAY.name());
        // 如果交易日志不为空且交易类型不在需要的列表中，将交易日志置为 null
        if (transLog != null && !transTypes.contains(transLog.getTransType())) {
            transLog = null;
        }
        // 如果交易日志为空
        if (transLog == null) {
            // 如果还款交易业务对象中的期数列表为空，返回 null
            if (CollectionUtils.isEmpty(repayTransBo.getStageNoList())) {
                return null;
            }
            // 获取期数列表中的最小期数
            int beginStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
            // 获取期数列表中的最大期数
            int endStage = repayTransBo.getStageNoList().stream().max(Integer::compareTo).get();
            // 构建交易日志查询条件
            TransLogCondition condition = TransLogCondition.builder()
                    .bank(repayTransBo.getBank())
                    .stageOrderNo(repayTransBo.getOrderNo())
                    .beginStage(beginStage)
                    .endStage(endStage)
                    .build();
            // 根据查询条件查询不包含大字段的交易日志
            transLog = transLogService.getTransLogNoBlobByCondition(condition);
            // 如果交易日志不为空且交易结果不是失败，返回该交易日志，否则返回 null
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                return transLog;
            } else {
                return null;
            }
        }
        // 返回交易日志信息
        return transLog;
    }

    /**
     * incomeNotify 接口更新还呗状态，发DUE_ADJUST事件
     *
     * @param context
     * @param stageOrder
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSubRepayPlanByDueAdjustAndNotSettle(StandIncomeNotifyContext context, StageOrder stageOrder) {
        IncomeNotify incomeNotify = context.getIncomeNotify();
        List<SubRepayPlanItemBo> subRepayPlanItemBos = subRepayPlanService.querySubRepayPlanByOrderNo(stageOrder.getStageOrderNo(), stageOrder.getFund());
        Map<Integer, StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBoMap = context.getStageIncomeBos().stream().collect(Collectors.toMap(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo, Function.identity()));

        List<SubRepayPlanItemBo> updateSubPlanList = subRepayPlanItemBos.stream().filter(itemBo -> stageIncomePlanBoMap.containsKey(itemBo.getStageNo())).map(itemBo -> {
            StandIncomeNotifyContext.StageIncomePlanBo incomePlanBo = stageIncomePlanBoMap.get(itemBo.getStageNo());
            IncomeNotify.NotifyPlan notifyPlan = incomePlanBo.getNotifyPlan();
            SubRepayPlanItemBo updateItemBo = new SubRepayPlanItemBo();
            BeanUtils.copyProperties(itemBo, updateItemBo);
            updateItemBo.setHbRepaidTime(incomeNotify.getRepaymentDate());
            if (Optional.ofNullable(notifyPlan.getRealRepayAmount()).orElse(0) > 0) {
                updateItemBo.setHbStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
            }
            if (notifyPlan.getLeftAmount() == 0 && notifyPlan.getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                updateItemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
            }

            updateItemBo.setRepayMode(Optional.ofNullable(itemBo.getRepayMode()).orElse(getRepayMode(incomeNotify.getExt(), incomeNotify.getDeductChannel(), itemBo.getFund())));

            updateItemBo.setExtraComponent(buildExtraComponent(updateItemBo, incomeNotify.getDeductChannel(), incomeNotify));

            return updateItemBo;
        }).collect(Collectors.toList());

        Map<String, SubRepayPlanItemBo> subRepayPlanItemBoMap = subRepayPlanItemBos.stream().collect(toMap(p -> subLoanNoAndStageKey(p.getSubLoanReceiptNo(), p.getStageNo()), Function.identity()));
        subRepayPlanRepository.updateSubRepayPlanDueAdjust(updateSubPlanList, subRepayPlanItemBoMap);
        // 更新子借据还呗状态
        if (stageOrder.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.name())) {
            subLoanReceiptRepository.updateHbStatus2PayOff(stageOrder);
        }
    }

    private static String buildExtraComponent(SubRepayPlanItemBo itemBo, String deductChannel, IncomeNotify incomeNotify) {
        if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == itemBo.getHbStatus()) {
            return itemBo.getExtraComponent();
        }
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        if (org.springframework.util.StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel()) && !org.springframework.util.StringUtils.isEmpty(deductChannel)) {
            clearingExtraComponentBo.setDeductChannel(itemBo.getFund().equals(deductChannel) ? BankEnum.FOCUS_LOAN_XD.name() : DeductChannelEnum.PAYMENT.name());
        }
        return JSON.toJSONString(clearingExtraComponentBo);
    }

    private String getRepayMode(String ext, String deductChannel, String fund) {
        if (org.springframework.util.StringUtils.isEmpty(ext)) {
            return RepayTypeEnum.OFFLINE.name();
        }
        JSONObject jsonObject = JSONObject.parseObject(ext);
        boolean onLine = jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online");
        boolean multiShare = jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare");
        boolean fundDeduct = org.springframework.util.StringUtils.isEmpty(deductChannel) ? Boolean.FALSE : fund.equals(deductChannel);
        return (onLine && (multiShare || fundDeduct)) ? RepayTypeEnum.ONLINE.name() : RepayTypeEnum.OFFLINE.name();
    }

    /**
     * 用于构建子还款计划项的内部类
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    private static class BuildSubItemBo {
        // 还款计划项 Map，键为期数
        private Map<Integer, RepayPlanItemBo> repayPlanItemBoMap;
        /**
         * 订单数据
         */
        private StageOrder stageOrder;
        /**
         * 当前表里最新的数据
         */
        Map<String, SubRepayPlanItemBo> subRepayPlanItemBoMap;
        /**
         * 扣款渠道
         */
        private String deductChannel;
        /**
         * 还款上下文
         */
        private RepayTransBo repayTransBo;

        /**
         * 本次要更新的分期信息
         */
        private List<Integer> rStageList;

        /**
         * 放款过程参数
         */
        private LendProcessParam lendProcessParam;

        /**
         * 子订单试算BO
         * key为子借据号，value是子借据试算数据
         */
        private Map<String, SubLoanRepayTrialBo> subLoanTrialBo;
    }
}
