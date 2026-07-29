package cn.caijiajia.accountingoperation.common.bo.workorder;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * date 2019/7/25
 * time 上午10:06
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayReverseBo {
    /**
     * 审核人
     */
    private String auditor;

    /**
     * 工单号
     */
    private String workOrderNo;

    /**
     * 入账流水号
     */
    private String incomeSerial;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 审核日期
     */
    private Date date;

    /**
     * 工单状态
     */
    private WorkOrderStatusEnum workOrderStatusEnum;

    /**
     * 踢退原因
     */
    private String rejectReason;

}
