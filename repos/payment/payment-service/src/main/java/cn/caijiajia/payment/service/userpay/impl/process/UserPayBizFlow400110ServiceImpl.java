package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.constant.ChannelRouterDecisionCodeEnum;
import cn.caijiajia.payment.service.userpay.util.RouterConvertUtils;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 代扣策略后置处理
 * 1.组装 sparking 输出
 * 2.构建流程参数：是否使用兜底配置参数
 * 3.构建流程参数：可用渠道列表大小
 */
@Slf4j
@PaymentProcess(value = BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400110)
public class UserPayBizFlow400110ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        return createSuccessProcessResult();
    }

    @Override
    public void refreshFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

        Map<String, Object> factMap = processContext.getFacts();

        // 1.解析策略输出结果
        Boolean useDefaultConfig = Boolean.FALSE;
        try {

            // 解析路由结果
            addUserPayApplyContextPayRouterResult(userPayApplyContext, factMap);
        } catch (Exception e) {
            // 使用默认配置-解析异常
            useDefaultConfig = Boolean.TRUE;
            log.warn("resolvePayRouterStrategyResp error", e);
        }

        // 2.设置是否使用默认配置参数
        addFactUseDefaultConfig(userPayApplyContext.getPayRouterResultFullParam(), factMap, useDefaultConfig);

        // 3.设置渠道列表大小参数
        addFactChannelListSize(userPayApplyContext, factMap);

        // 4.清理无用参数减小 fact 容量
        clearingFact(userPayApplyContext, processContext);
    }

    private void clearingFact(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        UserInfoBo userInfo = userPayApplyContext.getUserInfo();
        String uid = userInfo.getUid();
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CLEARING_USER_PAY_FACT_PARAM, uid)) {
            return;
        }
        Map<String, Object> factMap = processContext.getFacts();
        factMap.put("availableChannelInfo", null);
        factMap.put("settings", null);
        factMap.put("OUTPUT", null);
        factMap.put("unavailableChannelRuleInfo", null);
        factMap.put("unavailableChannelCode", null);
        factMap.put("channelCostInfo", null);
        factMap.put("availableChannels", null);
    }
    /**
     * 解析支付路由策略
     *
     * @param factMap
     * @return
     */
    private void addUserPayApplyContextPayRouterResult(UserPayApplyContext userPayApplyContext, Map<String, Object> factMap) {
        PayRouterResultBo payRouterResult = payRouterStrategyResp2Result(factMap);
        userPayApplyContext.setPayRouterResultFullParam(payRouterResult);
    }

    /**
     * 策略输出结果 2 PayRouterResult
     * @param factMap
     * @return
     */
    private PayRouterResultBo payRouterStrategyResp2Result(Map<String, Object> factMap) {
        PayRouterResultBo payRouterResult = new PayRouterResultBo();
        payRouterResult.setDecisionResult(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT)));
        payRouterResult.setDecisionCode(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_CODE)));
        // 渠道列表
        String availableChannelStr = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_AVAILABLE_CHANNELS));
        payRouterResult.setAvailableChannelList(availableChannelsStr2List(availableChannelStr));
        payRouterResult.setDecisionMessage(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_MESSAGE)));
        // 费率
        String channelCostInfoStr = RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_CHANNEL_COST_INFO));
        payRouterResult.setChannelCostInfoMap(channelCostInfoStr2Map(channelCostInfoStr));
        return payRouterResult;
    }

    /**
     * 设置流程参数 useDefaultConfig：是否使用默认配置
     *
     * @param payRouterResult
     * @param factMap
     */
    private void addFactUseDefaultConfig(PayRouterResultBo payRouterResult, Map<String, Object> factMap, Boolean useDefaultConfig) {
        factMap.put(BizFlowFactConstants.ROUTER_PROCESS_USE_DEFAULT_CONFIG, useDefaultConfig.toString());
        if (useDefaultConfig) {
            // 解析 sparking 结果异常，使用兜底配置
            return;
        }

        if (Objects.isNull(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT))
                && Objects.isNull(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_AVAILABLE_CHANNELS))){
            // 策略执行结果(decisionResult)为null 且 渠道列表字段(availableChannels)为null 使用兜底列表
            factMap.put(BizFlowFactConstants.ROUTER_PROCESS_USE_DEFAULT_CONFIG, Boolean.TRUE.toString());
            return;
        }

        if (CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            // 无可用渠道
            if (Objects.equals(payRouterResult.getDecisionCode(), ChannelRouterDecisionCodeEnum.NOT_FOUND_CHANNEL.getCode())
                    || Objects.equals(payRouterResult.getDecisionCode(), ChannelRouterDecisionCodeEnum.INVALID_PARAM.getCode())) {
                // 策略返回-使用默认配置
                factMap.put(BizFlowFactConstants.ROUTER_PROCESS_USE_DEFAULT_CONFIG, Boolean.TRUE.toString());
                return;
            }

            // todo-gzz: 安全：无可用渠道列表是否使用兜底配置
        }
    }

    /**
     * 设置流程参数 channelListSize：可用渠道数量
     *
     * @param userPayApplyContext
     * @param factMap
     */
    private void addFactChannelListSize(UserPayApplyContext userPayApplyContext, Map<String, Object> factMap) {

        PayRouterResultBo payRouterResult = userPayApplyContext.getPayRouterResultFullParam();
        if (Objects.isNull(payRouterResult)
                || CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            factMap.put(BizFlowFactConstants.CHANNEL_LIST_SIZE, 0);
        }

        factMap.put(BizFlowFactConstants.CHANNEL_LIST_SIZE, payRouterResult.getAvailableChannelList().size());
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
     * 解析并获取渠道费用信息
     *
     * @param channelCostInfo
     * @return
     */
    public Map<String, BigDecimal> channelCostInfoStr2Map(String channelCostInfo) {
        Map<String, String> stringStringMap = deserializeToStringMap(channelCostInfo);
        if (stringStringMap.isEmpty()) {
            return Collections.emptyMap();
        }


        Map<String, BigDecimal> channelCostMap = Maps.newHashMap();
        try {
            for (Map.Entry<String, String> entry : stringStringMap.entrySet()) {
                if (Objects.nonNull(entry.getValue()) && StringUtils.isNotBlank(entry.getValue())) {
                    channelCostMap.put(entry.getKey(), new BigDecimal(String.valueOf(entry.getValue()).trim()));
                }
            }
        } catch (Exception e) {
            log.warn("channelCostInfoStr2Map error", e);
        }
        return channelCostMap;
    }

    /**
     * 反序列化
     *
     * @param mapToString
     * @return
     */
    private Map<String, String> deserializeToStringMap(String mapToString) {
        if (Objects.isNull(mapToString) || mapToString.isEmpty()) {
            return Collections.emptyMap();
        }
        if (Objects.equals(mapToString, "{}")) {
            return Collections.emptyMap();
        }
        String mapStr = mapToString.substring(1, mapToString.length() - 1);
        String[] strings = mapStr.split(",");
        Map<String, String> dataMap = new HashMap<>();
        for (String string : strings) {
            String[] split = string.split("=", 2);
            String key = split[0];
            String value = split[1];
            if (org.springframework.util.StringUtils.hasLength(key)) {
                dataMap.put(key.trim(), value);
            }
        }
        return dataMap;
    }
}
