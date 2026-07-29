package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LeLogMonitorEntranceKey {

    /**
     * leLogMonitorEntranceKey
     */
    LEND_APPLY_COMMIT_BIZ_FLOW_NOT_SUPPORT("lendApply_commit_bizFlow_not_support", "bizFlow流程不支持指定交易"),
    LEND_APPLY_COMMIT_ENTRANCE_EXCEPTION("lendApply_commit_entrance_exception", "借款申请入口异常"),
    LEND_APPLY_COMMIT_BIZ_FLOW_EXCEPTION("lendApply_commit_bizFlow_exception", "借款申请bizFlow流程异常"),
    LEND_APPLY_COMMIT_BIZ_FLOW_ERROR("lendApply_commit_bizFlow_error", "借款申请bizFlow流程状态ERROR"),

    RECEIVE_MSG_AUDIT_RESULT_EXCEPTION("receive_msg_audit_result_exception", "接收消息风控审核结果异常"),
    RECEIVE_MSG_DOCKING_RESULT_EXCEPTION("receive_msg_docking_result_exception", "接收消息资方放款结果异常"),
    RECEIVE_MSG_BX_CALLBACK_EXCEPTION("receive_msg_bx_callback_exception", "接收消息百信回调结果异常"),
    RECEIVE_MSG_BIZ_FLOW_ERROR("receive_msg_bizFlow_error", "接收消息bizFlow流程状态ERROR"),

    BIZ_FLOW_CONCURRENT_REQUEST("bizFlow_concurrent_request", "bizFlow并发请求异常"),
    REBUILD_APPLY_COMMIT_EXCEPTION("rebuild_apply_commit_exception", "重建请求提交异常"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    LeLogMonitorEntranceKey(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
