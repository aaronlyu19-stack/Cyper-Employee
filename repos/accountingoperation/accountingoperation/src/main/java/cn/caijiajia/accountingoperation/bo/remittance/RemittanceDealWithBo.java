package cn.caijiajia.accountingoperation.bo.remittance;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * date 2019/8/27
 * time 上午9:54
 *
 * @author lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemittanceDealWithBo {
    /**
     * 任务号
     */
    private String taskNo;

    /**
     * 审核人
     */
    private String approver;

    /**
     * 审核日期
     */
    private Date auditorDate;

    /**
     * 踢退原因
     */
    private String rejectReason;

    /**
     * 备注信息
     */
    private String message;

    /**
     * 扩展信息
     */
    private String extend;

    /**
     * 目标状态
     */
    private WorkOrderStatusEnum sourceStatus;

    /**
     * 目标状态
     */
    private WorkOrderStatusEnum targetStatus;

    /**
     * 订单号
     */
    private List<String> orderNos;

}
