package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2019/1/16
 * Time:下午1:39
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor

public class OfflineRepayWorkOrderBo {
    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 任务号
     */
    private String taskOrderNo;
    /**
     * 审核人员
     */
    private String auditor;
    /**
     * 工单状态
     */
    private WorkOrderStatusEnum status;
    /**
     * 踢退原因
     */
    private String rejectReason;
    /**
     * 审核日期
     */
    private Date auditDate;
    /**
     * 其他信息
     */
    private String message;
    /**
     * 静态页面
     */
    private String description;


}
