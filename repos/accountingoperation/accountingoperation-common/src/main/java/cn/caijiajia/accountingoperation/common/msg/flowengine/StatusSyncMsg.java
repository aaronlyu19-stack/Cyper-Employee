package cn.caijiajia.accountingoperation.common.msg.flowengine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by wuyichao on 2017/7/17.
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusSyncMsg {
    /**
     * 工单类型
     */
    private String orderType;

    /**
     * 工单号
     */
    private String orderNo;

    /**
     * 工单状态
     */
    private String status;

    /**
     * 审核人员
     */
    private String operator;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 踢退原因
     */
    private String rejectReason;

}
