package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Date:2019/1/16
 * Time:下午2:47
 *
 * @author:lilongsheng
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FlowplusWorkOrderMsg {
    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 任务号
     */
    private String orderNo;
    /**
     * 审核人
     */
    private String operator;
    /**
     * 其他信息
     */
    private String message;
    /**
     * 工单状态
     */
    private String status;
    /**
     * 工单类型
     */
    private String orderType;
    /**
     * 踢退原因
     */
    private String rejectReason;
    /**
     * 机构号
     */
    private String enterprise;
    /**
     * BPM踢退原因
     */
    private String reason;

    /**
     * 工单发起人
     */
    private String operatorUid;

    /**
     * 工单发起人
     */
    private String startUid;
}
