package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/7/2
 * time 下午3:22
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class CallbackFlowplusReq {
    /**
     * 工单号（AO生成）
     */
    private String workOrderNo;

    /**
     * 工单状态
     */
    private String status;

    /**
     * 任务号（flowplus生成）
     */
    private String taskNo;

    /**
     * 审核人员
     */
    private String operator;

    /**
     * 异常信息
     */
    private String message;

    /**
     * 踢退原因
     */
    private String rejectReason;

    /**
     * 任务号
     */
    private String orderNo;

    /**
     * 机构号
     */
    private String enterprise;

    /**
     * 工单发起人
     */
    private String operatorUid;
}
