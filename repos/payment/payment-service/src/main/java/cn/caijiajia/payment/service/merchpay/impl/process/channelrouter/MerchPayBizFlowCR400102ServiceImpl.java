package cn.caijiajia.payment.service.merchpay.impl.process.channelrouter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.userpay.util.RouterConvertUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道路由-策略执行结果后置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400102)
public class MerchPayBizFlowCR400102ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }

    @Override
    protected void refreshFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {
        Map<String, Object> factMap = processContext.getFacts();

        // 1.解析策略输出结果
        try {
            // 解析路由结果
            addMerchPayApplyContextPayRouterResult(merchPayApplyContext, factMap);
        } catch (Exception e) {
            // 使用默认配置-解析异常
            log.warn("merchPay resolvePayRouterStrategyResp error", e);
        }

        // 预留节点-是否使用默认配置
        factMap.put(BizFlowFactConstants.ROUTER_PROCESS_USE_DEFAULT_CONFIG, false);

        // 2.设置渠道列表大小参数
        addFactChannelListSize(merchPayApplyContext.getPayRouterResultBoFullParam(), processContext);

        // 3.刷新渠道相关配置
        refreshChannelConfig(merchPayApplyContext.getPayRouterResultBoFullParam(), processContext);

        // 4.清理无用参数减小 fact 容量
        clearingFact(merchPayApplyContext, processContext);
    }

    private void clearingFact(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {
        MerchPayUserInfo merchPayUserInfo = merchPayApplyContext.getMerchPayUserInfo();
        String uid = merchPayUserInfo.getUid();
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CLEARING_MERCH_PAY_FACT_PARAM, uid)) {
            return;
        }
        Map<String, Object> factMap = processContext.getFacts();
        factMap.put("OUTPUT", null);
        factMap.put("bizCodeChannelList", null);
    }

    /**
     * 解析代付路由策略
     *
     * @param factMap
     * @return
     */
    private void addMerchPayApplyContextPayRouterResult(MerchPayApplyContext merchPayApplyContext, Map<String, Object> factMap) {
        PayRouterResultBo payRouterResult = payRouterStrategyResp2Result(merchPayApplyContext, factMap);
        merchPayApplyContext.setPayRouterResultBoFullParam(payRouterResult);
    }

    /**
     * 策略输出结果 2 PayRouterResult
     *
     * @param merchPayApplyContext 执行上下文
     * @param factMap              策略输出结果
     * @return 代付路由结果
     */
    private PayRouterResultBo payRouterStrategyResp2Result(MerchPayApplyContext merchPayApplyContext,
                                                           Map<String, Object> factMap) {

        PayRouterResultBo payRouterResult = new PayRouterResultBo();
        payRouterResult.setDecisionResult(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT)));
        payRouterResult.setDecisionCode(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_CODE)));

        // 付款方来源
        String paySource = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.PAY_SOURCE));
        payRouterResult.setPaySource(paySource);

        // 渠道列表
        List<ThirdPartyChannel> availableChannelList = this.getAvailableChannelList(merchPayApplyContext, factMap, paySource);
        payRouterResult.setAvailableChannelList(availableChannelList);

        if (!Objects.isNull(factMap.get(BizFlowFactConstants.BUS_MOD))) {
            payRouterResult.setBusMod(String.valueOf(factMap.get(BizFlowFactConstants.BUS_MOD)));
        }

        payRouterResult.setDecisionMessage(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_MESSAGE)));
        // 费率
        String channelCostInfoStr = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_CHANNEL_COST_INFO));
        if (!StringUtils.isBlank(channelCostInfoStr)) {
            payRouterResult.setChannelCost(new BigDecimal(channelCostInfoStr.trim()));
        }
        // 审批流key
        String approvalProcessKey = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_KEY_RESPONSE));
        payRouterResult.setApprovalProcessKey(approvalProcessKey);
        // 流程参数
        factMap.put(BizFlowFactConstants.NEED_APPROVAL_PROCESS_CONDITION, false);
        if (!StringUtils.isBlank(approvalProcessKey)) {
            // 需要审批
            factMap.put(BizFlowFactConstants.NEED_APPROVAL_PROCESS_CONDITION, true);

            // 发起人uid
            String approvalProcessStartUid = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_START_UID_RESPONSE));
            payRouterResult.setApprovalProcessStartUid(approvalProcessStartUid);
        }
        // 审批流标题
        String approvalProcessKeyTitle = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_TITLE_RESPONSE));
        payRouterResult.setApprovalProcessTitle(approvalProcessKeyTitle);
        // 审批流程任务描述
        String approvalProcessDescription = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_DESCRIPTION_RESPONSE));
        payRouterResult.setApprovalProcessDescription(approvalProcessDescription);
        // 任务简要说明（用于移动端显示）
        String approvalProcessSummary = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_SUMMARY_RESPONSE));
        payRouterResult.setApprovalProcessSummary(approvalProcessSummary);
        // 支付方式
        String merchPayWay = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.MERCH_PAY_WAY_RESPONSE));
        payRouterResult.setMerchPayWay(merchPayWay);
        // 通知方式
        String notifyWay = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.NOTIFY_WAY));
        payRouterResult.setNotifyWay(notifyWay);
        // 拦截方式
        String interceptResultStatus = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.INTERCEPT_RESULT_STATUS));
        payRouterResult.setInterceptResultStatus(interceptResultStatus);
        // 策略中配置的阈值
        String thresholdValue = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.THRESHOLD_VALUE_RESPONSE));
        payRouterResult.setThresholdValue(thresholdValue);
        // 触发工单审批原因
        String reason = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.APPROVAL_PROCESS_REASON));
        payRouterResult.setApprovalProcessReason(reason);

        return payRouterResult;
    }

    private List<ThirdPartyChannel> getAvailableChannelList(MerchPayApplyContext merchPayApplyContext,
                                                            Map<String, Object> factMap,
                                                            String paySource) {
        String availableChannelStr = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_AVAILABLE_CHANNEL));

        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        if (PaymentConstants.YMJS_BIZ_CODE.equals(merchPayTransInfo.getBizCode())
                && PaymentConstants.YMJS_PAY_SOURCE_UPSTREAM_DEF.equals(paySource)) {
            // 异名结算且输出策略为上游指定时，使用上游传入的支付渠道和商户号（策略输出了渠道时，使用策略输出的渠道）
            if (StringUtils.isEmpty(availableChannelStr)) {
                availableChannelStr = merchPayTransInfo.getPayChannel();
            }
            log.info("异名结算-上游定义场景，使用支付渠道：{}", availableChannelStr);
        }

        return availableChannelsStr2List(availableChannelStr);
    }

    /**
     * 设置流程参数 channelListSize：可用渠道数量
     *
     * @param payRouterResult
     * @param processContext
     */
    private void addFactChannelListSize(PayRouterResultBo payRouterResult, ProcessContext<MerchPayContext> processContext) {

        if (Objects.isNull(payRouterResult)
                || CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            processContext.addFact(BizFlowFactConstants.CHANNEL_LIST_SIZE, 0);
            return;
        }

        processContext.addFact(BizFlowFactConstants.CHANNEL_LIST_SIZE, payRouterResult.getAvailableChannelList().size());
    }

    /**
     * 渠道列表数据类型转换，String to List
     *
     * @param availableChannels
     * @return
     */
    private List<ThirdPartyChannel> availableChannelsStr2List(String availableChannels) {
        if (StringUtils.isBlank(availableChannels)) {
            return Lists.newArrayList();
        }

        // 渠道列表
        List<ThirdPartyChannel> channelList = new ArrayList<>();
        // 判断返回的渠道代码是否合法，不合法的移除
        String[] channelArrays = availableChannels.split(",");
        for (String channel : channelArrays) {
            try {
                channelList.add(ThirdPartyChannel.valueOf(channel));
            } catch (Exception e) {
                log.warn("存在非法的渠道代码 -> 支付：{}", channel, e);
            }
        }
        return channelList;
    }

    /**
     * 刷新渠道相关配置
     *
     * @param payRouterResult
     * @param processContext
     */
    private void refreshChannelConfig(PayRouterResultBo payRouterResult, ProcessContext<MerchPayContext> processContext) {

        if (Objects.isNull(payRouterResult)
                || CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            return;
        }

        ThirdPartyChannel thirdPartyChannel = payRouterResult.getAvailableChannelList().get(0);
        if (Objects.isNull(thirdPartyChannel)) {
            return;
        }
        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = merchPayConfigV2.getThirdPartyChannelConfig(thirdPartyChannel);
        if (Objects.isNull(thirdPartyChannelConfig)) {
            return;
        }

        processContext.addFact(BizFlowFactConstants.NEED_OPEN_ACCOUNT, thirdPartyChannelConfig.isNeedOpenAccount());
    }

}
