package cn.caijiajia.channelcoreapi.api.consumer;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 授信结果消息消费
 *
 * @author liuchenglong
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class CreditResultConsumer {

    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 处理授信结果消息
     *
     * @param creditApplyAuditBO 消息
     */
    public void receiveLendResult(@Payload CreditApplyAuditBO creditApplyAuditBO) {
        try {
            final String message = creditApplyAuditBO.toString();
            log.info("收到授信结果消息:{}", message);

            final String channel = creditApplyAuditBO.getChannel();
            final String lawId = creditApplyAuditBO.getLawId();

            // 查询进件记录
            final CreditApplyBO creditApplyBO = creditApplyService.loadCreditApplyByLawId(channel, lawId);
            if (creditApplyBO == null) {
                log.warn("未找到该用户对应的申请记录-忽略, channel:{}, lawId:{}", channel, lawId);
                return;
            }

            // 获取 bizKeyFlow 并检查是否为 null
            String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(Method.CREDIT_SUBMIT.getMethod());
            if (bizKeyFlow == null) {
                log.warn("未找到对应的 bizKeyFlow, channel:{}, lawId:{}", channel, lawId);
                return;
            }

            // 回调 bizflow
            ParameterThreadLocal.setRequestChannel(channel);
            Map<String, Object> params = new HashMap<>();
            bizFlowService.callBackBizFlowV2(lawId, bizKeyFlow, params);

        } catch (Exception e) {
            // 基础架构的经营计划工具在调用 bizFlowClient.callbackBizFlow 加锁失败会抛 RuntimeException异常，没有指定Code码
            /// 手动排除这类错误避免生产很多ERROR错误
            final String msg = (e instanceof RuntimeException) ?ExceptionUtil.getSimpleMessage(e)
                    : StrUtil.NULL;
            // ExceptionCodeEnum.CONCURRENT_REQUEST code 没有定义get方法
            boolean ifAbsent = StrUtil.contains(msg,  "CONCURRENT.001");
            if (ifAbsent) {
               log.warn("处理授信结果消息时发发生Bizflow锁定失败", e);
            } else 
               log.error("处理授信结果消息时发生异常", e);
        }
    }

}
