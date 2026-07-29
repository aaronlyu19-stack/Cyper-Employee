package cn.caijiajia.customeroperation.common.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：审批记录表
 *
 * @author 刘豪
 * @date 2024/4/30 16:13
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalLogVo {

    /**
     * 信息字段编码
     */
    @ApiModelProperty("code")
    private String code;
    /**
     * 信息分类， 基本信息 联系人信息，工作信息，地址信息
     */
    @ApiModelProperty("templateType")
    private String templateType;
    /**
     * 审批类型 CUSTOMER_TEMPLATE
     */
    @ApiModelProperty("approvalType")
    private String approvalType;
    /**
     * 审批编号
     */
    @ApiModelProperty("approvalNo")
    private String approvalNo;
    /**
     * 审批编号
     */
    @ApiModelProperty("approvalUrl")
    private String approvalUrl;
    /**
     * 流水号
     */
    @ApiModelProperty("bizSerial")
    private String bizSerial;

    /**
     * 状态：AUDITED(审批通过(不生效))/REFUSE(审批拒绝)/SUCCESS(生效)
     */
    @ApiModelProperty("approvalStatus")
    private String approvalStatus;
    /**
     * 创建人
     */
    @ApiModelProperty("createdBy")
    private String createdBy;
    /**
     * 创建日期
     */
    @ApiModelProperty("createdAt")
    private String createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("updatedAt")
    private String updatedAt;
}