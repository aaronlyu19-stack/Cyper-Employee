package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 非CBS银行流水标准化转换规则操作日志
 */
@Data
@ApiModel(value = "非CBS银行流水标准化转换规则操作日志")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransParseRuleOperationLogResp {

    /**
     * 操作时间
     */
    @ApiModelProperty(value = "操作时间")
    private Date createdAt;

    /**
     * 操作人
     */
    @ApiModelProperty(value = "操作人")
    private String createdBy;

    /**
     * BPM单号
     */
    @ApiModelProperty(value = "BPM单号")
    private String bpmOrderNo;

    /**
     * BPM跳转链接
     */
    @ApiModelProperty(value = "BPM跳转链接")
    private String bpmOrderUrl;

    /**
     * BPM更新时间
     */
    @ApiModelProperty(value = "BPM更新时间")
    private Date bpmUpdateAt;

    /**
     * BPM更新人
     */
    @ApiModelProperty(value = "BPM更新人")
    private String bpmUpdateBy;

    /**
     * BPM审核状态
     */
    @ApiModelProperty(value = "BPM审核状态")
    private String bpmAuditStatus;

}
