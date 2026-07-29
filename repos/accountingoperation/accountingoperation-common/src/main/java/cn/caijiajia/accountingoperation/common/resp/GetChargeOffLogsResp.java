package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/27
 * Time:下午2:14
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeOffLogsResp {
    /*
     * 销账时间
     * */
    private String chargeOffTime;
    /*
     * 销账金额
     * */
    private Integer amount;
    /*
     * 销账操作人员
     * */
    private String chargeOffId;
    /*
     * 部门信息
     * */
    private String deptInfo;
    /*
     * 备注
     * */
    private String chargeOffType;

    /**
     * 工单号
     */
    private String workNo;

    /**
     * 工单发单时间
     */
    private String workOrderSubmitTime;

    /**
     * 任务状态
     */
    private String taskStatus;

    /**
     * 备注
     */
    private String remark;
}
