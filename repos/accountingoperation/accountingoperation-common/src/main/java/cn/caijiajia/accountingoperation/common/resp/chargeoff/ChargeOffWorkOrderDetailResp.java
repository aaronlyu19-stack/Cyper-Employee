package cn.caijiajia.accountingoperation.common.resp.chargeoff;

import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 销账工单查询详情
 * create date: 2020/12/21
 * @author yuzhimin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChargeOffWorkOrderDetailResp {

    @ApiModelProperty("转账日期")
    private String transDate;

    @ApiModelProperty("转账时间")
    private String transTime;

    @ApiModelProperty("转账金额")
    private Integer transAmount;

    @ApiModelProperty("摘要")
    private String summary;

    @ApiModelProperty("流水号")
    private String bankSerial;

    @ApiModelProperty("付方名称")
    private String paymentName;

    @ApiModelProperty("付方账号")
    private String paymentAccount;

    @ApiModelProperty("开户行")
    private String openAccountBank;

    @ApiModelProperty("还款渠道")
    private String repayChannel;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("挂账日期")
    private String chargeUpDate;

    @ApiModelProperty("挂账ID")
    private String chargeUpId;

    @ApiModelProperty("入账金额")
    private Integer incomeAmount;

    @ApiModelProperty("退款金额")
    private Integer refundAmount;

    @ApiModelProperty("溢缴款")
    private Integer overflowAmount;

    @ApiModelProperty("挂帐-备注")
    private String chargeUpRemark;

    @ApiModelProperty("销账类型")
    private String chargeOffType;

    @ApiModelProperty("销账金额")
    private Integer chargeOffAmount;

    @ApiModelProperty("操作日期")
    private String operateDate;

    @ApiModelProperty("销账备注")
    private String chargeOffRemark;

    @ApiModelProperty("附件列表")
    private List<TemplateFileBo> fileList;
}
