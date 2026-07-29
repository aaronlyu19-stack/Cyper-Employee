package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.service.constant.ChannelRouterConstants;
import cn.caijiajia.payment.service.constant.ChannelRouterDecisionCodeEnum;
import cn.caijiajia.payment.domain.bo.common.decision.input.ChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ChannelRouterOutput;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * ChannelRouterDecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:02
 */
@Slf4j
public abstract class ChannelRouterDecisionService<Input extends ChannelRouterInput,Output extends ChannelRouterOutput>
        extends BizFlowDecisionService<Input,Output> {

    /**
     * 日志监控Key定义
     */
    private static final String LOG_MONITOR_KEY = "channel_router";

    /**
     * 从bizflow结果中提取业务输出
     * @param resp
     * @return
     */
    @Override
    protected Output extractBizFlowResult(BizflowResp resp) {
        // 提取业务数据
        Output output = super.extractBizFlowResult(resp);
        // 检查返回结果
        checkOutput(output);
        // 日志监控数据源
        MetricsLogger.logJson(LOG_MONITOR_KEY, getMetricsBizObject(output));
        return output;
    }

    /**
     * 输出处理
     * @param output
     */
    @Override
    protected void handleOutput(ChannelRouterOutput output) {
        if (Objects.nonNull(output)
                && Objects.equals(output.getAvailableChannels(), ChannelRouterConstants.YIDUN_NULL)){
            output.setAvailableChannels("");
        }
    }

    /**
     * 检查bizflow返回结果
     * @param output
     */
    private void checkOutput(ChannelRouterOutput output) {
        if (Objects.nonNull(output)){
            Assert.hasText(output.getDecisionResult(), "调用Bizflow成功，但没有返回：decisionResult");
            Assert.hasText(output.getDecisionCode(), "调用Bizflow成功，但没有返回：decisionCode");
        }
    }

    /**
     * 处理异常
     *
     * @param e
     */
    @Override
    protected void handleException(Exception e) {
        // 日志监控数据源
        MetricsLogger.logJson(LOG_MONITOR_KEY, getMetricsBizObject());
        super.handleException(e);
    }

    /**
     * 渠获取道路由日志监控数据对象
     */
    private ChannelRouterMetricsBizObject getMetricsBizObject(ChannelRouterOutput output) {
        ChannelRouterMetricsBizObject object = new ChannelRouterMetricsBizObject();
        object.setType(getBizFlowKey());
        object.setCode(output.getDecisionCode());
        object.setValue(getCurrentContext().getExecuteTime());
        object.setAvailableChannels(output.getAvailableChannels());
        return object;
    }

    /**
     * 渠获取道路由日志监控数据对象
     */
    private ChannelRouterMetricsBizObject getMetricsBizObject() {
        ChannelRouterMetricsBizObject object = new ChannelRouterMetricsBizObject();
        object.setType(getBizFlowKey());
        object.setCode(ChannelRouterDecisionCodeEnum.UNKNOWN.getCode());
        object.setValue(getCurrentContext().getExecuteTime());
        return object;
    }

    /**
     * 渠道路由日志监控数据对象
     */
    @Data
    private static class ChannelRouterMetricsBizObject {
        /**
         * 路由类型
         * @see BizFlowKeyCode#getBizKey()
         */
        private String type;
        /**
         * 代码标识
         * @see ChannelRouterDecisionCodeEnum#getCode()
         */
        private String code;
        /**
         * 可可用渠道
         */
        private String availableChannels;
        /**
         * 耗时
         */
        private Long value;
    }
}
