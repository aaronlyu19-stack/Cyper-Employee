package cn.caijiajia.repayfront.middleware.mq.consumer.dto;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/3/13
 */
@Data
public class RepayAuditBpmResultMsg {

    /**
     * 工单发起人的uid
     */
    private String startUid;

    /**
     * BPM 订单号
     */
    private String orderNo;

    /**
     * bizSerial
     */
    private String bizSerial;

    /**
     * 审批人姓名
     */
    private String operator;

    /**
     * 发起人姓名
     */
    private String startName;

    /**
     * 当前工单状态
     */
    private String status;
}
