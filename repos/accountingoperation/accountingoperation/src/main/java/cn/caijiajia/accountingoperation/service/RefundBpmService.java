package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.RefundStatus;
import cn.caijiajia.accountingoperation.domain.Refund;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yuyizhao
 */
@Service
public class RefundBpmService {
    /*** 流程中 ***/
    private static final String STATUS_APPROVED = "STATUS_APPROVED";
    /*** 已结案（审批全部通过） ***/
    private static final String STATUS_APPROVING = "STATUS_APPROVING";
    /*** 已过期 ***/
    private static final String STATUS_EXPIRED = "STATUS_EXPIRED";
    /*** 被踢退 ***/
    private static final String STATUS_REJECTED = "STATUS_REJECTED";

    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    public ProcessInstanceResp auditRequest(Refund refund) {
        Map<String, Object> variables = new HashMap<>();
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey("accountingoperation_refund_work_flow")
                // 任务摘要
                .issue(refund.getRefundSecondReasonName())
                // 任务描述
                .description(refund.getRefundReasonDetail())
                //任务简要说明（用于移动端显示）
                .summary(refund.getRefundSecondReasonName())
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    public RefundStatus mappingStatus(String status) {
        if (STATUS_APPROVED.equals(status)) {
            return RefundStatus.APPROVED;
        }
        if (STATUS_REJECTED.equals(status)) {
            return RefundStatus.REJECTED;
        }
        return RefundStatus.AUDITING;
    }

}
