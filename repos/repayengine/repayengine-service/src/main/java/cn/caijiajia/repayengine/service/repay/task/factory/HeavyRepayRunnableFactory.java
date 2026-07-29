package cn.caijiajia.repayengine.service.repay.task.factory;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * @description: 重资产还款并行执行线程
 * @author: wuqingwu
 * @create: 2023/09/04 11:36
 */
@Slf4j
@Component
public class HeavyRepayRunnableFactory {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;


    @Autowired
    private IRepayCommonTrialService repayTrialService;



    /**
     *  preRepay 校验
     * @return
     */
    public Runnable getCheckPreRepayTask(BaseRepaymentBill baseRepaymentBill, String cardNo, CopyOnWriteArrayList<String> errorMsgList, CountDownLatch countDownLatch, RepayWay repayWay, String bizSerial){
        return new Runnable() {
            @Override
            public void run() {
                try {
                    List<StagePlanItem> stagePlanItemList = baseRepaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
                    getPreRepayResp(baseRepaymentBill, cardNo, stagePlanItemList, baseRepaymentBill.getRepayAmount(),repayWay,bizSerial);
                    baseRepaymentBill.setHeavyAssetFailedflag(Boolean.FALSE);
                } catch (Exception e){
                    baseRepaymentBill.setHeavyAssetFailedflag(Boolean.TRUE);
                    baseRepaymentBill.fetchExtInfo().setMessage(e.getMessage());
                    errorMsgList.add(REUtils.mappingResultDesc(e.getMessage()));
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }
            }
        };
    }

    public Runnable getFundStageOrderInfoTask(BaseRepaymentBill baseRepaymentBill, CopyOnWriteArrayList<String> errorMsgList, CountDownLatch countDownLatch){
        return new Runnable() {
            @Override
            public void run() {
                try {
                    StageOrderItem stageOrderItem = baseRepaymentBill.getStageOrderItemList().get(0);
                    BankStageOrderBo fundStageOrderInfo = getFundStageOrderInfo(baseRepaymentBill.getUid(), baseRepaymentBill.getAssetBank(), baseRepaymentBill.getAssetId(), stageOrderItem);

                    refreshBaseRepayBillStageOrderInfo(stageOrderItem, fundStageOrderInfo);
                } catch (Exception e){
                    baseRepaymentBill.setHeavyAssetFailedflag(Boolean.TRUE);
                    baseRepaymentBill.fetchExtInfo().setMessage(e.getMessage());
                    errorMsgList.add(REUtils.mappingResultDesc(e.getMessage()));
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }
            }
        };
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

        Map<String, List<BankStagePlanBo>> stagePlanNoBankStagePlanBoMap = fundStageOrderInfo.getStagePlans().stream().collect(Collectors.groupingBy(BankStagePlanBo::getStagePlanNo));
        stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
            List<BankStagePlanBo> bankStagePlanBoList = stagePlanNoBankStagePlanBoMap.get(stagePlanItem.getStagePlanNo());
            if (!CollectionUtils.isEmpty(bankStagePlanBoList)) {
                BankStagePlanBo bankStagePlanBo = bankStagePlanBoList.get(0);
                // 是否结清信息
                stagePlanItem.setFundPayOff(StagePlanStatusEnum.PAY_OFF.name().equals(bankStagePlanBo.getFundStatus()));
                // 扣款方式信息
                stagePlanItem.setFundDeductFlag(bankStagePlanBo.getDeductFlag());
            }
        });
    }

    private PreRepayResp getPreRepayResp(BaseRepaymentBill repaymentBill, String cardNo, List<StagePlanItem> stagePlanItemList, int remainAmount,RepayWay repayWay, String bizSerial) {
        //协商还款订单不进行preRepay校验
        if(stagePlanItemList.stream().anyMatch(item -> BooleanUtils.isTrue(item.getNegotiateOrder()))){
            return null;
        }

        if(!configFunctions.preRepayCheckGray(repayWay,repaymentBill.getAssetBank().name(),repaymentBill.getAssetId(),repaymentBill.getUid())){
            return null;
        }
        List<String> stagePlanNoList = stagePlanItemList.stream().filter(item -> item.getAmount() != null && item.getAmount() > 0).map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        Map<String, List<StagePlanItem>> stageOrderItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        PreRepayReq preRepayReq = repaymentBillSplitter.buildPreRepayReq(repaymentBill.getUid(), cardNo, stagePlanNoList, repaymentBill.getAssetBank(), remainAmount, stageOrderItemMap, repaymentBill.getDeductBillExtInfo(),repayWay);
        //还款视图埋点
        preRepayReq.setRepayLiftToken(bizSerial);
        return bankGateWayClient.preRepay(preRepayReq);
    }



    /**
     *  还款试算
     * @return
     */
    public Runnable getRepayTrialTask(BaseRepaymentBill repaymentBill, RepayApplyBo repayApplyBo, CopyOnWriteArrayList<String> errorMsgList, CountDownLatch countDownLatch){
        return new Runnable() {
            @Override
            public void run() {
                try {
                    RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,null);

                    checkRepayTrialResp(repayTrialV3Resp, repaymentBill);

                    repaymentBill.fetchExtInfo().setEarlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE == repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getEarlySettleType());
                    repaymentBill.fetchExtInfo().setFeeAmount(calAmt(repayTrialV3Resp, ComponentsEnum.FEE));
                    repaymentBill.fetchExtInfo().setEarlySettleFee(calAmt(repayTrialV3Resp,ComponentsEnum.EARLY_SETTLE_FEE));
                    repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, null, repayApplyBo);
                    //更新试算后的分期信息
                    refreshPlanInfo(repayTrialV3Resp,repaymentBill);
                    repaymentBill.setHeavyAssetFailedflag(Boolean.FALSE);
                } catch (Exception e){
                    repaymentBill.setHeavyAssetFailedflag(Boolean.TRUE);
                    repaymentBill.fetchExtInfo().setMessage(e.getMessage());
                    errorMsgList.add(REUtils.mappingResultDesc(e.getMessage()));
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }
            }
        };
    }


    /**
     *  还款试算
     * @return
     */
    public Runnable dealRepayTrialTask(BaseRepaymentBill repaymentBill, RepayApplyBo repayApplyBo, CopyOnWriteArrayList<String> errorMsgList, CountDownLatch countDownLatch){
        return new Runnable() {
            @Override
            public void run() {
                try {
                    RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,null);

                    checkTrialResp(repayTrialV3Resp, repaymentBill);

                    repaymentBill.fetchExtInfo().setEarlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE == repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getEarlySettleType());
                    repaymentBill.fetchExtInfo().setFeeAmount(calAmt(repayTrialV3Resp, ComponentsEnum.FEE));
                    repaymentBill.fetchExtInfo().setEarlySettleFee(calAmt(repayTrialV3Resp,ComponentsEnum.EARLY_SETTLE_FEE));
                    repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, null, repayApplyBo);
                    //更新试算后的分期信息
                    refreshPlanInfo(repayTrialV3Resp,repaymentBill);
                    repaymentBill.setHeavyAssetFailedflag(Boolean.FALSE);
                } catch (Exception e){
                    repaymentBill.setHeavyAssetFailedflag(Boolean.TRUE);
                    repaymentBill.fetchExtInfo().setMessage(e.getMessage());
                    errorMsgList.add(REUtils.mappingResultDesc(e.getMessage()));
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }
            }
        };
    }

    /**
     * 成分金额计算
     * @return
     */
    private Integer calAmt(RepayTrialV3Resp repayTrialV3Resp, ComponentsEnum componentsEnum) {
        if(repayTrialV3Resp == null || CollectionUtils.isEmpty(repayTrialV3Resp.getStageOrderRepayComponentList())){
            return null;
        }
        List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList = repayTrialV3Resp.getStageOrderRepayComponentList().stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
            return null;
        }
        List<RepayComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(repayComponentInfoList)){
            return null;
        }
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepayComponentInfo::getRepayAmount).sum();
    }

    private void refreshPlanInfo(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        //取出试算后还款金额大于0的订单号
        List<String> orderNoList = repayTrialV3Resp.getStageOrderRepayComponentList().stream()
                .filter(item -> item.getRepayAmount() > 0).map(RepayTrialV3Resp.StageOrderRepayComponent::getStageOrderNo)
                .collect(Collectors.toList());
        //取出试算后还款金额大于0的分期号map
        Map<String,List<RepayTrialV3Resp.StagePlanRepayComponent>> planAmountByPlanMap = repayTrialV3Resp.getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .filter(item -> item.getPlanRepayAmount() > 0)
                .collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getStagePlanNo));
        if(CollectionUtils.isEmpty(orderNoList) || MapUtils.isEmpty(planAmountByPlanMap)){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR,"试算返回数据异常");
        }
        Set<String> planNoList = planAmountByPlanMap.keySet();
        repaymentBill.getStageOrderItemList().stream().filter(stageOrderItem -> orderNoList.contains(stageOrderItem.getStageOrderNo()))
                .forEach(stageOrderItem -> {
                    //过滤出本次还款分期
                    stageOrderItem.setStagePlanItemList(stageOrderItem.getStagePlanItemList().stream()
                            .filter(stagePlanItem -> planNoList.contains(stagePlanItem.getStagePlanNo()))
                            .collect(Collectors.toList()));
                    //赋值分期还款金额
                    stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
                        RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent = planAmountByPlanMap.get(stagePlanItem.getStagePlanNo()).get(0);
                        stagePlanItem.setAmount(stagePlanRepayComponent.getPlanRepayAmount());
                        // 还款场景
                        stagePlanItem.setRepayScene(stagePlanRepayComponent.getRepayScene());
                        // 回灌方式
                        stagePlanItem.setRechargeType(stagePlanRepayComponent.getRechargeType());
                    });
                });
    }


    private void checkRepayTrialResp(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        if (repaymentBill.getRepayAmount() != repayTrialV3Resp.getRepayAmount()) {
            log.warn(String.format(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getMsg(),
                    repaymentBill.getRepayAmount(), repayTrialV3Resp.getRepayAmount()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(repayTrialV3Resp.getRepayAmount()));
        }
    }
    private void checkTrialResp(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        if (repaymentBill.getRepayAmount() != repayTrialV3Resp.getRepayAmount()) {
            log.warn(String.format(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getMsg(),
                    repaymentBill.getRepayAmount(), repayTrialV3Resp.getRepayAmount()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(repayTrialV3Resp.getRepayAmount()));
        }
        List<RepayTrialV3Resp.StagePlanRepayComponent> repayComponentList = repayTrialV3Resp.getStageOrderRepayComponentList().stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList).flatMap(Collection::stream)
                .filter(item -> StringUtils.isBlank(item.getRepayScene())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(repayComponentList)){
            log.warn(String.format(ErrorCode.REPAY_TRIAL_ERROR.getMsg(),repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getStageOrderNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR, repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getStageOrderNo());
        }
    }
}
