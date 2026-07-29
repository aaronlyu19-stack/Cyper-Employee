package cn.caijiajia.hbloandeal.lend.v2.trialscheme;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * 会员试算接口入参；
 */
@Data
@NoArgsConstructor
public class VipLendTrialSchemeReq {

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id（客户端不用传）")
    private String uid;

    @NotEmpty(message = "借款金额不能为空！")
    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @NotEmpty(message = "期数不能为空")
    @ApiModelProperty("期数")
    private Integer stage;

    @NotBlank(message = "还款方式不能为空")
    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("借款卡Id")
    private String lendCardId;

    @ApiModelProperty("还款卡Id")
    private String repayCardId;

    /**
     * 客户端第一调用试算接口，该值传值为null，服务端返回优惠券列表，并默认选择第一个；
     * 该字段和couponId字段，在第一次试算调用后的传值，就根据用户的优惠券选择来决定；
     */
    @ApiModelProperty("是否使用优惠券")
    private Boolean useCoupon;

    @ApiModelProperty("优惠券ID")
    private String couponId;

    @ApiModelProperty("保险是否重新试算")
    private boolean disableInsure;

    @ApiModelProperty("轻资产资金包")
    private String lightOfBankAndAssetId;

    @ApiModelProperty("会员产品编码")
    private String vipProductCode;

    @ApiModelProperty("是否勾选会员产品")
    private Boolean selectVipProduct;

    @ApiModelProperty("还款计划页面是否展示会员栏位")
    private Boolean showRepayVipItem;

    @ApiModelProperty("金额超出范围二次路由标识")
    private Boolean amountOverSecondReRouteFlag;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("用户当前是否勾选会员，展示权益场景情况下用来判断回收会员券")
    private Boolean hasSelectedVip;

}