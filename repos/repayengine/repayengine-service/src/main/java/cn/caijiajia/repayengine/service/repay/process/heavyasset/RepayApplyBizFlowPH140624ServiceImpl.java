package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.factory.HeavyRepayRunnableFactory;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 获取资方数据
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140624)
public class RepayApplyBizFlowPH140624ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ThreadPoolTaskExecutor heavyAssetSyncExecutor;

    @Autowired
    private HeavyRepayRunnableFactory heavyRepayRunnableFactory;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140624;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        try {
            // 填充资金订单信息到上下文中
            fullParamFundOrderInfo2Context(repayApplyBo);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "集成资金账到业务上下文「PH140624」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void fullParamFundOrderInfo2Context(RepayApplyBo repayApplyBo) throws InterruptedException {
        // 分期制目前只支持一种支付方式
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        List<BaseRepaymentBill> baseRepaymentBillList = repayApplyBo.getRepaymentBillList();

        if (!needQueryFundOrderInfo(payToolItemList, baseRepaymentBillList)) {
            // 目前只有非合并支付方式 及 还款单中只有单订单还款单需查询资金方订单信息(订单维度拆分还款单信息第一次还款单拆分逻辑（RepayApplyBizFlowPH130817ServiceImpl.simpleRepayMerged）等同)
            return;
        }

        if (baseRepaymentBillList.size() > 1) {
            // 多线程查询资金方订单信息并同步到还款单中

            fullParamFundOrderInfo2ContextThread(baseRepaymentBillList);
            return;
        }

        BaseRepaymentBill baseRepaymentBill = baseRepaymentBillList.get(0);
        StageOrderItem stageOrderItem = baseRepaymentBill.getStageOrderItemList().get(0);
        BankStageOrderBo fundStageOrderInfo = getFundStageOrderInfo(baseRepaymentBill.getUid(), baseRepaymentBill.getAssetBank(), baseRepaymentBill.getAssetId(), stageOrderItem);
        refreshBaseRepayBillStageOrderInfo(stageOrderItem, fundStageOrderInfo);
    }

    private void fullParamFundOrderInfo2ContextThread(List<BaseRepaymentBill> baseRepaymentBillList) throws InterruptedException {
        CopyOnWriteArrayList<BaseRepaymentBill> baseRepaymentBillConcurrentList = new CopyOnWriteArrayList<>(baseRepaymentBillList);
        CopyOnWriteArrayList<String> errorMsgList = new CopyOnWriteArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(baseRepaymentBillConcurrentList.size());
        baseRepaymentBillConcurrentList.stream().forEach(item -> {
            heavyAssetSyncExecutor.execute(heavyRepayRunnableFactory.getFundStageOrderInfoTask(item, errorMsgList, countDownLatch));
        });
        boolean await = countDownLatch.await(configs.getHeavyRepaySynWaitMilliSeconds(), TimeUnit.MILLISECONDS);
        if (countDownLatch.getCount() > 0) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR,"获取资金订单信息超时");
        }
        if(CollectUtils.isNotEmpty(baseRepaymentBillList.stream().filter(BaseRepaymentBill::getHeavyAssetFailedflag).collect(Collectors.toList()))){
            throw new CjjClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getCode(), buildMsg(errorMsgList));
        }
    }

    private String buildMsg(CopyOnWriteArrayList<String> errorMsgList) {
        if(CollectionUtils.isEmpty(errorMsgList)){
            return "查询资金订单信息异常";
        }
        return String.join(",", errorMsgList);
    }

    private boolean needQueryFundOrderInfo(List<PayToolItem> payToolItemList, List<BaseRepaymentBill> baseRepaymentBillList) {
        if (simpleRepayMerged(payToolItemList)) {
            // 目前只有非合并支付方式 及 还款单中只有单订单还款单需查询资金方订单信息(订单维度拆分还款单信息第一次还款单拆分逻辑（RepayApplyBizFlowPH130817ServiceImpl.simpleRepayMerged）等同)
            return false;
        }
        if (baseRepaymentBillList.stream().anyMatch(baseRepaymentBill -> !CollectionUtils.isEmpty(baseRepaymentBill.getStageOrderItemList()) && baseRepaymentBill.getStageOrderItemList().size() > 1)) {
            // 还款单中只有单订单还款单需查询资金方订单信息
            return false;
        }

        return true;
    }

    private boolean simpleRepayMerged(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            PayType payType = payToolList.get(0).getPayType();
            return payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY
                    || payType == PayType.FUND_OFFLINE_PAY || payType == PayType.ALIPAY_SDK;
        }
        throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR);
    }

    /**
     * 资金订单信息同步到上下文参数中
     *
     * @param stageOrderItem
     * @param fundStageOrderInfo
     */
    private void refreshBaseRepayBillStageOrderInfo(StageOrderItem stageOrderItem, BankStageOrderBo fundStageOrderInfo) {

        if (!Objects.isNull(fundStageOrderInfo) && CollectionUtils.isEmpty(fundStageOrderInfo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, fundStageOrderInfo.getOrderNo());
        }

        if (Objects.isNull(fundStageOrderInfo)) {
            stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
                // 是否结清信息
                stagePlanItem.setFundPayOff(true);
                // 扣款方式信息
                stagePlanItem.setFundDeductFlag(null);
            });
            return;
        }

        Map<Integer, List<BankStagePlanBo>> stagePlanNoBankStagePlanBoMap = fundStageOrderInfo.getStagePlans().stream().collect(Collectors.groupingBy(BankStagePlanBo::getStageNo));
        stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
            List<BankStagePlanBo> bankStagePlanBoList = stagePlanNoBankStagePlanBoMap.get((int)stagePlanItem.getStageNo());
            if (!CollectionUtils.isEmpty(bankStagePlanBoList)) {
                BankStagePlanBo bankStagePlanBo = bankStagePlanBoList.get(0);
                // 是否结清信息
                stagePlanItem.setFundPayOff(StagePlanStatusEnum.PAY_OFF.name().equals(bankStagePlanBo.getFundStatus()));
                // 扣款方式信息
                stagePlanItem.setFundDeductFlag(bankStagePlanBo.getDeductFlag());
            }
        });
    }

    /**
     * 查询资金订单信息
     *
     * @param uid
     * @param assetBank
     * @param assetId
     * @param stageOrderItem
     * @return
     */
    private BankStageOrderBo getFundStageOrderInfo(String uid, BankEnum assetBank, String assetId, StageOrderItem stageOrderItem) {
        String assetBankName = assetBank.name();
        if (configFunctions.checkBankAsset(assetBankName, assetId)) {
            // 策略入参默认处理，已配置的资金包不需要获取资方状态，按照资方已结清处理。主要针对历史老资金包。
            return null;
        }

        String stageOrderNo = stageOrderItem.getStageOrderNo();

        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(stageOrderNo)
                .bank(assetBankName)
                .uid(uid)
                .build();
        BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(getStageOrderReq);
        if (Objects.isNull(bankStageOrderBo)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        return bankStageOrderBo;
    }

}
