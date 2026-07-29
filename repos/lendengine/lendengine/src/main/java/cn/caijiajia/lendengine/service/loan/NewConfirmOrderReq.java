package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.loan.common.Coupon;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/04/30 18:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewConfirmOrderReq {
    /**
     * 订单号;
     */
    @NotNull(message = "orderNo 不能够为空")
    private String orderNo;


    /**
     * 放款银行;
     */
    @NotNull(message = "bank 不能够为空")
    private String bank;


    /**
     * 资产 id;
     */
//    @NotNull(message = "assetId 不能够为空") // 以后加上
    private String assetId;


    /**
     * 优惠券信息;
     *
     * @deprecated 不应该依赖其他应用提供的对象
     */
    @Deprecated
    private Coupon coupon;

    /**
     * 优惠券信息;
     */
    private cn.caijiajia.lendengine.bo.Coupon couponInput;

    // 真实放款卡CardId
    private String lendCardId;

    // 资方分期明细
    private BankStageOrderBo bankOrderInfoBo;

    /**
     * 放款时间
     */
    private Date lendDate;

    private String lendFundCode;


    private String creationSerial;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("申请金额")
    private Integer applyPrincipal;

    @ApiModelProperty("营销减免本金")
    private Integer reducePrincipal;


    /**
     * 外部风险机构
     */
    private String outerRiskCode;
}
