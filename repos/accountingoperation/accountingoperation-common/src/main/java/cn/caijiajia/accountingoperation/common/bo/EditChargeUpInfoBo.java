package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2019/2/22
 * @Time 下午7:11
 * @Author LiLongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class EditChargeUpInfoBo {
    /*
     * 修改时间
     * */
    private String updateTime;

    /*
     * 修改内容
     * */
    private String updateParameter;

    /*
     * 修改前
     * */
    private String beforeUpdateValue;

    /*
     * 修改后
     * */
    private String afterUpdateValue;

    /*
     * 修改人员
     * */
    private String operator;

    /*
     * 部门信息
     * */
    private String deptInfo;

    /*
     * 备注
     * */
    private String remark;

    /**
     * 工单号
     */
    private String workOrderNo;

    /**
     * 任务号
     */
    private String taskNo;

    /**
     * 操作人uid
     */
    private String afterRepayUid;

    /**
     * 操作人uid
     */
    private String beforeRepayUid;
}
