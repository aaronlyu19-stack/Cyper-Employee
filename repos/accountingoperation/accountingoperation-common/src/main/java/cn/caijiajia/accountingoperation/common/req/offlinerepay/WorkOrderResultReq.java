package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;

import java.util.Date;

/**
 * Date:2019/1/18
 * Time:下午4:16
 *
 * @author:lilongsheng
 */
@ApiModel("工单结果反馈请求参数")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class WorkOrderResultReq {
    /*
     * 工单状态CLOSED（包括异常关闭，逾期关闭，踢退关闭），FINISHED（成功结案）
     * */
    @NotBlank(message = "工单状态不能为空")
    private String status;
    /*
     * 工单结果
     * */
    @NotBlank(message = "工单处理结果不能为空")
    private String result;
    /*
     * 工单号
     * */
    @NotBlank(message = "工单号不能为空")
    private String workOrderNo;
    /*
     * 关闭原因
     * */
    private String rejectReason;
    /*
     * 审核人（踢退审核人，卡在逾期的审核人）
     * */
    private String auditor;
    /*
     * 审核时间(踢退时间，结案时间，以及逾期时间)
     * */
    private Date auditDate;

}
