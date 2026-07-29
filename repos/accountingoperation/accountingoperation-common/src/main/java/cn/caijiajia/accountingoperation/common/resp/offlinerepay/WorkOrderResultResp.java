package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2019/1/18
 * Time:下午4:17
 *
 * @author:lilongsheng
 */
@ApiModel("工单结果反馈响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderResultResp {
    /*
     * 工单状态CLOSED（包括异常关闭，逾期关闭，踢退关闭），FINISHED（成功结案）
     * */
    private String status;
    /*
     * 工单结果
     * */
    private String result;
    /*
     * 工单号
     * */
    private String workOrderNo;

}
