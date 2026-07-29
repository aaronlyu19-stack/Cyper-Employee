package cn.caijiajia.fundcore.feign.raisecredit.req;

import cn.caijiajia.loanutil.enums.AuditStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Created by wangfeng on 2018/7/12.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询用户审核状态响应参数")
public class AuditStatusResp {

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("总审核状态")
    private AuditStatus auditStatus;

    @ApiModelProperty("重资产审核状态")
    private String heavyAuditStatus;

    @ApiModelProperty("轻资产审核状态")
    private String lightAuditStatus;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("身份证号")
    private String identificationNo;

    @ApiModelProperty("审核结束时间")
    private Date auditFinishAt;

    @ApiModelProperty("重资产审核结束时间")
    private Date heavyFinishAt;

    @ApiModelProperty("申请渠道")
    private String applyChannel;

    @ApiModelProperty("拒绝原因")
    private String refuseReason;

    @ApiModelProperty("第一次重资产通过时间")
    private Date firstHeavyAcceptedAt;

    @Deprecated
    @ApiModelProperty("申请结束时间")
    private Date createdAt;

    @ApiModelProperty("申请结束时间新")
    private Date startAuditAt;
}
