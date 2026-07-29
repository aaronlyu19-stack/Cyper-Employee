package cn.caijiajia.repayfront.common.vo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.common.constant.AuditStatusVoEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
@Data
@ApiModel(description = "还款审核记录VO")
public class AuditRecordVo {

    @NotBlank(message = "auditSubmitNo 不能为空")
    @ApiModelProperty("还款审核提交号，全局唯一")
    private String auditSubmitNo;

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("还款申请请求业务流水号，关联上游业务流程")
    private String bizSerial;

    @ApiModelProperty("全链路追踪ID，用于关联预审、审核、还款全流程（可选）")
    private String repayFlowId;

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("用户uid")
    private String uid;

    /**
     * 参考该枚举类{@link RepayCategory}
     *
     * @see RepayCategory
     */
    @NotNull(message = "repayCategory 不能为空")
    @ApiModelProperty("还款类型")
    private String repayCategory;

    /**
     * RepayCategory.STAGE时，此值为借款订单号：orderNo
     * RepayCategory.BILL时，此值为账期
     */
    @NotBlank(message = "repayElementNo 不能为空")
    @ApiModelProperty("借款订单号或还享花账期")
    private String repayElementNo;

    /**
     * 参考该枚举类{@link AuditStatusVoEnum}
     *
     * @see AuditStatusVoEnum
     */
    @NotNull(message = "auditStatus 不能为空")
    @ApiModelProperty("审批状态")
    private String auditStatus;

    @ApiModelProperty("审批人备注，用于描述审批结果")
    private String approverRemark;

    @NotNull(message = "auditSubmitTime 不能为空")
    @ApiModelProperty("审核提交时间")
    private Date auditSubmitTime;

    @NotNull(message = "auditFinishTime 不能为空")
    @ApiModelProperty("审核结果更新时间")
    private Date auditFinishTime;
}
