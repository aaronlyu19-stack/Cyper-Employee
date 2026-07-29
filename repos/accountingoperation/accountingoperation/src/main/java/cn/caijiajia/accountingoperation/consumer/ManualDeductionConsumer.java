package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.acl.loan.LoanAccountTranslator;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.msg.ManualDeductResultNewMsg;
import cn.caijiajia.accountingoperation.common.msg.ManualDeductionResultMsg;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.FunSwitchWithUidGrayConfigEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.SceneCodeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.TManualFeeInfo;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.repository.IManualDeductionFlowRepository;
import cn.caijiajia.accountingoperation.service.ManualDeductionRpcService;
import cn.caijiajia.accountingoperation.service.impl.ManualDeductionServiceImpl;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.CardUtils;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cncharge.common.bo.msg.KeFuLoanFeePayResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgReq;
import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgResp;
import cn.caijiajia.productconfig.feignclient.proxy.ProductConfigFeignClientProxy;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradeorder.common.msg.TradeResultMsg;
import cn.caijiajia.tradeorder.common.resp.trade.ExecutableTradeDom;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ManualDeductionConsumer {

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private IManualDeductionFlowRepository manualDeductionFlowRepository;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    private Configs configs;

    @Autowired
    private ProductConfigFeignClientProxy productConfigFeignClientProxy;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private LoanAccountTranslator loanAccountTranslator;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private ManualDeductionServiceImpl manualDeductionService;
    @Autowired
    private EventProducer eventProducer;

    /**
     * Update the manual deduction f6low when accepting the deduction message from tradeorder.
     */
    public void receiveManualDeductionMessage(@Payload TradeResultMsg tradeResultMsg) {

        if (tradeResultMsg == null || StringUtils.isBlank(tradeResultMsg.getBizSerial())) {
            log.error("Accept the invalid manual deduction result message");
            return;
        }

        final String bizSerial = tradeResultMsg.getBizSerial();
        ManualDeductionFlow manualDeductionFlow = manualDeductionFlowRepository.getByBizSerial(bizSerial);

        if (manualDeductionFlow == null) {
            log.info("Cannot find the matched manual deduction record by given bizSerial: {} in message from repayengine", bizSerial);
        } else {
            String sourceStatus = manualDeductionFlow.getStatus();
            String newStatus = tradeResultMsg.getHandleStatus() == null ? null : tradeResultMsg.getHandleStatus().name();
            final boolean valid = this.manualDeductionRpcService.validateStatus(sourceStatus, newStatus);

            if (!valid) {
                log.warn("The status validation failed of {}, current status is: {}, to be modified status: {}",
                        bizSerial, sourceStatus, newStatus);
                return;
            }

            manualDeductionFlow.setStatus(tradeResultMsg.getHandleStatus().name());
            String handleDesc = null;
            List<ExecutableTradeDom> executableTrades = tradeResultMsg.getExecutableTrades();
            if (CollectionUtils.isNotEmpty(executableTrades)) {
                handleDesc = executableTrades.get(0).getHandleDesc();
            }
            if (StringUtils.isBlank(handleDesc)) {
                handleDesc = tradeResultMsg.getHandleDesc();
            }
            manualDeductionFlow.setStatusDesc(handleDesc);
            manualDeductionFlow.setUpdatedAt(null);

            try {
                manualDeductionFlowRepository.updateByPrimaryKeySelective(manualDeductionFlow);

                // 短信发送过滤快鱼分期
                if (configs.getSendManualDeductionResultMsgSwitch() == 1
                        && !AccountingOperationUtil.isJXDUser(manualDeductionFlow.getUid())) {

                    if (Constants.Status.FAILURE.equals(newStatus) ||
                            Constants.Status.PART_SUCCESS.equals(newStatus) ||
                            Constants.Status.SUCCESS.equals(newStatus)) {
                        // 失败 部分扣款成功 全部扣款成功

                        // 构建需要发送的消息
                        ManualDeductionResultMsg manualDeductionResultMsg = buildManualDeductionResultMsg(manualDeductionFlow, tradeResultMsg);

                        // 发送人工扣款结果消息
                        accountingOperationProducer.sendManualDeductionResultMsg(manualDeductionResultMsg);

                    }

                }
            } catch (Exception exception) {
                log.error("Update the manual deduction flow failed, the given bizSerial: {}", bizSerial, exception);
            }
        }
    }

    /**
     * 接受repayengine消息
     * @param repayApplyResultMsg
     */
    public void receiveRepayengineManualDeductionMessage(@Payload RepayApplyResultMsg repayApplyResultMsg) {
        //消息消费区分灰度
        if(!manualDeductionService.getOpenSwitch(repayApplyResultMsg.getUid())) {
            return;
        }
        //消息判断
        if (repayApplyResultMsg == null || StringUtils.isBlank(repayApplyResultMsg.getBizSerial())) {
            log.error("Accept the invalid manual deduction result message");
            return;
        }
        //场景码判断
        if(!Objects.equals(repayApplyResultMsg.getSceneCode(), SceneCodeEnum.not_usr_mdt_old.name())) {
            return;
        }

        final String bizSerial = repayApplyResultMsg.getBizSerial();
        ManualDeductionFlow manualDeductionFlow = manualDeductionFlowRepository.getByBizSerial(bizSerial);

        if (manualDeductionFlow == null) {
            log.info("Cannot find the matched manual deduction record by given bizSerial: {} in message from repayengine", bizSerial);
        } else {
            //指定来源判断
            if(!Objects.equals(manualDeductionFlow.getUpdatedBy(), Constants.OPERATOR_OLD_DEDUCT)) {
                return ;
            }

            if(configs.getManualDeductV2().isPrintLogFlag()) {
                log.info("老人工扣款消费RE消息：{}", JSON.toJSONString(repayApplyResultMsg));
            }

            String sourceStatus = manualDeductionFlow.getStatus();
            RepayStatus msgStatus = repayApplyResultMsg.getStatus();
            String newStatus = msgStatus == null ? null : msgStatus.name();
            final boolean valid = this.manualDeductionRpcService.validateStatus(sourceStatus, newStatus);

            if (!valid) {
                log.warn("The status validation failed of {}, current status is: {}, to be modified status: {}",
                        bizSerial, sourceStatus, newStatus);
                return;
            }
            manualDeductionFlow.setStatus(msgStatus.name());
            manualDeductionFlow.setStatusDesc(repayApplyResultMsg.getMessage());
            manualDeductionFlow.setUpdatedAt(null);

            try {
                manualDeductionFlowRepository.updateByPrimaryKeySelective(manualDeductionFlow);
                // 短信发送过滤快鱼分期
                if (configs.getSendManualDeductionResultMsgSwitch() == 1
                        && !AccountingOperationUtil.isJXDUser(manualDeductionFlow.getUid())) {

                    if (Constants.Status.FAILURE.equals(newStatus) ||
                            Constants.Status.PART_SUCCESS.equals(newStatus) ||
                            Constants.Status.SUCCESS.equals(newStatus)) {
                        // 构建需要发送的消息
                        ManualDeductResultNewMsg manualDeductionResultMsg = buildRepayengineManualDeductionResultMsg(repayApplyResultMsg, manualDeductionFlow.getDeductCard());
                        // 发送人工扣款结果消息
                        if(configs.getEventSendConfig().isManualDeductSendOpen() ||
                                FunSwitchSmartGrayConfig.isSwitchOn(FunSwitchWithUidGrayConfigEnum.MANUAL_DEDUCT_EVENT_SEND_SWITCH, configs.getEventSendConfig().getDeductGrayConfig(), repayApplyResultMsg.getUid())){
                            log.info("receiveRepayengineManualDeductionMessage event");
                            eventProducer.send(cn.caijiajia.accountingoperation.constant.Constants.USR_RPY_MAN_OFL_DDT, manualDeductionFlow.getCreatedAt().getTime(), repayApplyResultMsg.getUid(), manualDeductionResultMsg);
                        }else {
                            accountingOperationProducer.sendManualDeductionResultMsgNew(manualDeductionResultMsg);
                        }

                        if(configs.getManualDeductV2().isPrintLogFlag()) {
                            log.info("老人工扣款发送短信消息：{}", JSON.toJSONString(manualDeductionResultMsg));
                        }
                    }
                }
            } catch (Exception exception) {
                log.error("Update the manual deduction flow failed, the given bizSerial: {}", bizSerial, exception);
            }
        }
    }

    /**
     * 构建发送消息体
     * @param repayApplyResultMsg
     * @return
     */
    private ManualDeductResultNewMsg buildRepayengineManualDeductionResultMsg(RepayApplyResultMsg repayApplyResultMsg, String deductCardId) {
        // 订单信息
        ManualDeductResultNewMsg msg = new ManualDeductResultNewMsg();
        RepayStatus status = repayApplyResultMsg.getStatus();
        msg.setRepayStatus(status.getCaption());
        msg.setRepaySuccessAmount(covertIsNull(repayApplyResultMsg.getSuccessAmount()));
        msg.setRepayFailureAmount(covertIsNull(repayApplyResultMsg.getFailureAmount()));
        msg.setSceneCode(repayApplyResultMsg.getSceneCode());
        msg.setUid(repayApplyResultMsg.getUid());
        msg.setFailCauseForCustomer("");

        // 还款失败安全话术转换
        if(status.equals(RepayStatus.FAILURE) || status.equals(RepayStatus.PART_SUCCESS)) {
            msg.setFailCauseForCustomer(manualDeductCommonService.getSafetyMsg(repayApplyResultMsg.getStandardCodeList()));
        }
        // 设置还款方式
        String repayWay = null;
        // 卡信息
        CardWrapper cardWrapper = cardProxy.getCard(deductCardId);
        if (cardWrapper != null) {
            String cardNo = cardWrapper.getCard().getCardNo();
            repayWay = "储蓄卡" + ((StringUtils.isNotEmpty(cardNo) && cardNo.length() > 4) ? StringUtils.substring(cardNo, cardNo.length() - 4) : null);
        }
        msg.setRepayWay(repayWay);

        StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(repayApplyResultMsg.getUid(), null, repayApplyResultMsg.getStageOrderNoList(), null, true, null, false);
        Set<String> businessTypeSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getBusinessType).collect(Collectors.toSet());
        msg.setBusinessType(String.join(",", businessTypeSet));
        Set<String> channelSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getChannel).collect(Collectors.toSet());
        msg.setChannel(String.join(",", channelSet));

        Set<String> productSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getProductCd).collect(Collectors.toSet());
        msg.setProductCds(String.join(",", productSet));

        msg.setReduceAmount(covertIsNull(repayApplyResultMsg.getReduceAmount()));
        msg.setRebackAmount(covertIsNull(repayApplyResultMsg.getRebackAmount()));
        msg.setRebackChannel(manualDeductCommonService.getRebackChannel(repayApplyResultMsg.getRebackChannel(),repayApplyResultMsg.getRebackCardNo()));
        return msg;
    }

    /**
     * 金额判断且转换
     * @param amount
     * @return
     */
    private Integer covertIsNull(Integer amount) {
        if (amount != null) {
            return amount;
        }
        return 0;
    }

    public void receiveLoanFeeManualDeductionMsg(@Payload KeFuLoanFeePayResult loanFeePayResult) {
        if (loanFeePayResult == null || StringUtils.isBlank(loanFeePayResult.getBizSerial())) {
            log.error("Accept the invalid loan fee manual deduction result message");
            return;
        }

        String bizSerial = loanFeePayResult.getBizSerial();
        ManualDeductionFlow manualDeduction = manualDeductionFlowRepository.getByBizSerial(bizSerial);
        List<TManualFeeInfo> manualFeeInfos = manualDeductionFlowRepository.getManualFeeInfoByBizSerial(bizSerial);
        Constants.Status.LoanFeeStatusDetail saveStatusDetail = Constants.Status.getLoanFeeStatusDetailMap().get(loanFeePayResult.getStatus());
        buildManualFeeInfoRecord(loanFeePayResult, manualFeeInfos, saveStatusDetail);

        if (manualDeduction == null) {
            log.info("Cannot find the matched manual deduction record by given bizSerial: {}", bizSerial);
        } else {
            manualDeduction.setStatus(saveStatusDetail.getSaveStatus());
            manualDeduction.setStatusDesc(saveStatusDetail.getDesc() + loanFeePayResult.getErrorMessage());
            manualDeductionFlowRepository.updateByPrimaryKeySelective(manualDeduction);
        }
    }

    private void buildManualFeeInfoRecord(KeFuLoanFeePayResult loanFeePayResult, List<TManualFeeInfo> manualFeeInfos, Constants.Status.LoanFeeStatusDetail saveStatusDetail) {
        if (CollectionUtils.isEmpty(manualFeeInfos)) {
            log.info("Cannot find the matched manual deduction record by given bizSerial: {}", loanFeePayResult.getBizSerial());
        } else {
            manualFeeInfos.forEach(v -> {
                ManualFeeInfo manualFeeInfo = new ManualFeeInfo();
                manualFeeInfo.setBizSerial(v.getBizSerial());
                manualFeeInfo.setStatus(saveStatusDetail.getSaveStatus());
                manualFeeInfo.setStatusDesc(saveStatusDetail.getDesc() + loanFeePayResult.getErrorMessage());
                manualDeductionFlowRepository.updateManualFeeInfo(manualFeeInfo);
            });
        }
    }

    private ManualDeductionResultMsg buildManualDeductionResultMsg(ManualDeductionFlow manualDeductionFlow, TradeResultMsg tradeResultMsg) {

        // 订单信息
        String orderNo = manualDeductionFlow.getOrderNo();
        StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(manualDeductionFlow.getUid(),null,Lists.newArrayList(orderNo),null,true,null, false);
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        Integer payOffStageCount = CollectionUtils.isEmpty(ordersInfo.getPlanInfoList())?0:ordersInfo.getPlanInfoList().stream().filter(e-> "PAY_OFF".equals(e.getLendStatus())).collect(Collectors.toList()).size();

        // 卡信息
        CardWrapper cardWrapper = cardProxy.getCard(manualDeductionFlow.getDeductCard());
        String cardNo = cardWrapper.getCard().getCardNo();

        // 发送最终态结果消息
        ManualDeductionResultMsg msg = ManualDeductionResultMsg.builder()
                .bizType_CN(transferBizType(ordersInfo.getBusinessType()))
                .bizType(ordersInfo.getBusinessType())
                .orderNo(ordersInfo.getOrderNo())
                .deductType(DeductTypeEnum.MANUAL_REPAY.name())
                .bankName(cardWrapper.getCard().getBankName())
                .orderBank(ordersInfo.getBank())
                .cardShortNo(CardUtils.getCardTailNumber(cardNo, 4))
                .uid(manualDeductionFlow.getUid())
                .totalStages(ordersInfo.getStage())
                .bizSerial(manualDeductionFlow.getBizSerial())
                .payOffStageCount(String.valueOf(payOffStageCount))
                .build();

        String newStatus = tradeResultMsg.getHandleStatus() == null ? null : tradeResultMsg.getHandleStatus().name();

        if (Constants.Status.FAILURE.equals(newStatus)) {

            // 扣款失败金额
            msg.setRepayAmount(tradeResultMsg.getAmount());
            if (!CollectionUtils.isEmpty(tradeResultMsg.getExecutableTrades())) {
                msg.setFailCause(tradeResultMsg.getExecutableTrades().get(0).getHandleDesc());
            } else {
                msg.setFailCause(tradeResultMsg.getHandleDesc());
            }

            // 扣款失败文案信息转义
//            ConvertToSafetyMsgResp safetyMsgResp = productconfigFeignDelegator.getStandardSpeech(ConvertToSafetyMsgReq.builder()
//                    .repayChannel(stageOrder.getBank())
//                    .repayMessage(msg.getFailCause()).build());


            ConvertToSafetyMsgResp safetyMsgResp = productConfigFeignClientProxy.getStandardSpeech(ConvertToSafetyMsgReq.builder()
                    .repayChannel(ordersInfo.getBank())
                    .repayMessage(msg.getFailCause()).build());
            msg.setFailCause(safetyMsgResp.getSafetyMessage());
            msg.setApiChannel(ordersInfo.getChannel());

            // 发送扣款失败的消息
            msg.setTrigger("REPAY_FAIL");

            return msg;
        }

        // 实际交易金额
        msg.setRepayAmount(tradeResultMsg.getActualAmount());
        // 获取账户剩余可用额度
        ArrayList<String> busTypes = Lists.newArrayList(ordersInfo.getBusinessType());
        Integer availableLimit = getAvailableLimit(manualDeductionFlow, busTypes);
//        GetAccountLimitReq getAccountReq = GetAccountLimitReq.builder()
//                .uid(manualDeductionFlow.getUid())
//                .businessTypes(busTypes)
//                .build();
//        List<AccountLimitResp> accountLimitResps = delegatorBuildService.getAccountLimit(getAccountReq);
//        Integer availableLimit = accountLimitResps.get(0).getAvailableLimit();
        msg.setAvailableLimit(availableLimit);

        if (Constants.Status.PART_SUCCESS.equals(newStatus)) {
            // 部分成功

            // 剩余扣款金额
            msg.setLeftAmount(tradeResultMsg.getAmount() - tradeResultMsg.getActualAmount());
            if (!CollectionUtils.isEmpty(tradeResultMsg.getExecutableTrades())) {
                msg.setFailCause(tradeResultMsg.getExecutableTrades().get(0).getHandleDesc());
            } else {
                msg.setFailCause(tradeResultMsg.getHandleDesc());
            }
            msg.setChannel(ordersInfo.getChannel());

            msg.setTrigger("REPAY_PARTIAL_SUCCESS");

        }

        if (Constants.Status.SUCCESS.equals(newStatus)) {
            // 发送扣款成功的消息

            msg.setTrigger("MANUAL_REPAY_SUCCESS");
            msg.setApiChannel(ordersInfo.getChannel());
        }

        return msg;
    }

    public Integer getAvailableLimit(ManualDeductionFlow manualDeductionFlow, ArrayList<String> busTypes) {
        List<GetLimitResp> limitResps = loanAccountTranslator.getLimitResps(manualDeductionFlow.getUid(), busTypes);
        return limitResps.get(0).getAvailableLimit();
    }

    public String transferBizType(String bizType) {
        String bizStr = bizType;

        if (configs.getBtBusinessTypes().contains(bizType) || BusinessTypeEnum.TRAFFIC_TRANSFER.toString().equals(bizType)) {
            bizStr = "账单分期";
        } else if (!org.springframework.util.CollectionUtils.isEmpty(configs.getBusinessTypesDescMap())
                && StringUtils.isNotEmpty(configs.getBusinessTypesDescMap().get(bizType))) {
            bizStr = configs.getBusinessTypesDescMap().get(bizType);
        }
        return bizStr;
    }

}