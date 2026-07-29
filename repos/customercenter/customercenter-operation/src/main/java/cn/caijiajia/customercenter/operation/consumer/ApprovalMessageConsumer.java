package cn.caijiajia.customercenter.operation.consumer;

import cn.caijiajia.customercenter.operation.service.ApprovalLogService;
import cn.caijiajia.idaas.common.req.flow.FlowMessage;
import cn.caijiajia.idaas.starter.flow.FlowMessageHandler;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 功能描述：审批接收信息处理服务
 *
 * @author 刘豪
 * @date 2024/4/30 18:11
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalMessageConsumer implements FlowMessageHandler {
    @Resource
    private ApprovalLogService approvalLogService;

    @Override
    public void onMessage(FlowMessage flowMessage) {
        if (flowMessage == null) {
            return;
        }
        log.info("审批接收信息处理服务,{}", JSON.toJSONString(flowMessage));
        approvalLogService.handleApprovalInfo(flowMessage.getOrderNo(), flowMessage.getResult());
    }

}
