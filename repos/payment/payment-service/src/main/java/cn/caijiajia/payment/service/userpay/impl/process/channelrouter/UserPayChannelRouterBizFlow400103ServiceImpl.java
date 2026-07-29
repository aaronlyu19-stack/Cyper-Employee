package cn.caijiajia.payment.service.userpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.util.RouterConvertUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 策略出参解析
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400103)
public class UserPayChannelRouterBizFlow400103ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayChannelRouterContext userPayChannelRouterContext) {
        return createSuccessProcessResult();
    }

    @Override
    public void refreshFacts(UserPayChannelRouterContext userPayChannelRouterContext, ProcessContext<UserPayContext> processContext) {

        Map<String, Object> factMap = processContext.getFacts();

        // 1.解析策略输出结果
        try {
            // 解析路由结果
            addUserPayApplyContextPayRouterResult(userPayChannelRouterContext, factMap);
        } catch (Exception e) {
            // 使用默认配置-解析异常
            log.warn("resolvePayRouterStrategyResp error", e);
        }

    }

    /**
     * 解析支付路由策略
     *
     * @param factMap
     * @return
     */
    private void addUserPayApplyContextPayRouterResult(UserPayChannelRouterContext userPayChannelRouterContext, Map<String, Object> factMap) {
        PayRouterResultBo payRouterResult = payRouterStrategyResp2Result(factMap);
        userPayChannelRouterContext.setPayRouterResultFullParam(payRouterResult);
    }

    /**
     * 策略输出结果 2 PayRouterResult
     *
     * @param factMap
     * @return
     */
    private PayRouterResultBo payRouterStrategyResp2Result(Map<String, Object> factMap) {
        PayRouterResultBo payRouterResult = new PayRouterResultBo();
        payRouterResult.setDecisionResult(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_RESULT)));
        payRouterResult.setDecisionCode(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_CODE)));

        payRouterResult.setDecisionMessage(RouterConvertUtils.parseFact(factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_DECISION_MESSAGE)));

        // 费率
        Object channelCostInfoObj = factMap.get(BizFlowFactConstants.STRATEGY_OUTPUT_CHANNEL_COST_INFO);
        if (!Objects.isNull(channelCostInfoObj)) {
            List<JSONObject> channelCostInfoList = JSONObject.parseArray(JSONObject.toJSONString(channelCostInfoObj), JSONObject.class);
            payRouterResult.setChannelCostInfoLinkedMap(parseChannelCostInfo(channelCostInfoList));
        }
        return payRouterResult;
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

    private LinkedHashMap<String, BigDecimal> parseChannelCostInfo(List<JSONObject> channelCostInfoList) {
        if (CollectionUtils.isEmpty(channelCostInfoList)) {
            return null;
        }

        LinkedHashMap<String, BigDecimal> channelCostMap = Maps.newLinkedHashMap();;
        channelCostInfoList.forEach(channelConstInfo -> {
            String channelCode = channelConstInfo.getString("channelCode");
            String channelCost = channelConstInfo.getString("channelCost");
            channelCostMap.put(channelCode, new BigDecimal(channelCost));
        });
        return channelCostMap;
    }

}
