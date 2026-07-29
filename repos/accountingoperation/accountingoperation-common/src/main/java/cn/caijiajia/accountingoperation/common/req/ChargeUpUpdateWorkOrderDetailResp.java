package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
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
public class ChargeUpUpdateWorkOrderDetailResp {

    @ApiModelProperty("流水号")
    private String bankSerial;

    @ApiModelProperty("转账日期")
    private String transDate;

    @ApiModelProperty("转账时间")
    private String transTime;

    @ApiModelProperty("挂账日期")
    private String chargeUpDate;

    @ApiModelProperty("付方名称")
    private String paymentName;

    @ApiModelProperty("付方账号")
    private String paymentAccount;

    @ApiModelProperty("转账金额")
    private BigDecimal transAmount;

    @ApiModelProperty("溢缴款")
    private BigDecimal overflowAmount;

    @ApiModelProperty("还款渠道")
    private String repayChannel;

    @ApiModelProperty("预约匹配用户信息的备注")
    private String matchRemark;

    @ApiModelProperty("预约匹配用户信息的备注类型：PHONE:手机号|UID:uid|CUSTOMER_NO:客户号｜DEFAULT:初始化")
    private String matchRemarkType;

    @ApiModelProperty("预约匹配用户信息的备注")
    private String preMatchRemark;

    @ApiModelProperty("预约匹配用户信息的备注类型：PHONE:手机号|UID:uid|CUSTOMER_NO:客户号｜DEFAULT:初始化")
    private String preMatchRemarkType;

    /**
     * 操作人uid
     */
    private String repayUid;

    /**
     * 操作人uid
     */
    private String preRepayUid;

    /**
     * 操作人name
     */
    private String repayName;

    /**
     * 之前操作人name
     */
    private String preRepayName;

    /**
     * 修改次数
     */
    private long updateCount;

    /**
     * 入账金额
     */
    private BigDecimal enterAmount;

}
