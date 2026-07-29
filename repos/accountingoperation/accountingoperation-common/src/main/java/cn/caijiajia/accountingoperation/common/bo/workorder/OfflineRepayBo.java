package cn.caijiajia.accountingoperation.common.bo.workorder;

import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/7/2
 * time 下午3:55
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayBo {
    /**
     * 挂账信息
     */
    private List<ChargeUpInfoBo> transferList;

    /**
     * 目标分期信息
     */
    private List<StagePlanDto> targetPlanBo;

    /**
     * 是否部分还款
     */
    private Boolean partialRepay;

    /**
     * 工单号(AO生成)
     */
    private String workOrderNo;

    /**
     * 任务号(flowplus生成)
     */
    private String taskOrderNo;

    /**
     * 发起人
     */
    private String operator;

    /**
     * 审核人
     */
    private String approver;

    /**
     * 工单状态
     */
    private WorkOrderStatusEnum workOrderStatusEnum;

}
