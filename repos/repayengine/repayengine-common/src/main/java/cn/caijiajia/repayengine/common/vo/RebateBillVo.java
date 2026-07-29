package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @description: 优惠返现
 * @author: wuqingwu
 * @create: 2024/03/01 17:20
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RebateBillVo {

    @ApiModelProperty("还款申请流水号[repayengine生成]")
    private String repayApplyNo;

    @ApiModelProperty("还款单流水号[repayengine生成]")
    private String repaymentBillNo;

    @ApiModelProperty("返现单流水号[repayengine生成]")
    private String rebateBillNo;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("订单编号")
    private String stageOrderNo;

    @ApiModelProperty("分期号号")
    private String stagePlanNo;

    @ApiModelProperty("返现金额")
    private Integer rebateAmount;

    @ApiModelProperty("返现状态")
    private RebateStatus rebateStatus;

    @ApiModelProperty("返现描述")
    private String rebateDesc;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资方Id")
    private String assetId;

    @ApiModelProperty("返现支付类型，DEBIT_CARD银行卡，DEBIT溢缴款")
    private String payType;

    @ApiModelProperty("返现账户号，卡号或账户号")
    private String payNo;

    @ApiModelProperty("返现创建时间")
    private Date createdAt;

    @ApiModelProperty("返现更新时间")
    private Date updatedAt;
}
