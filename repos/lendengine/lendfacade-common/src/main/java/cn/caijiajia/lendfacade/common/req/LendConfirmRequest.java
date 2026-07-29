package cn.caijiajia.lendfacade.common.req;

import cn.caijiajia.lendengine.common.bo.CorporateCardInfoBo;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@ApiModel(value = "借款确认请求")
public class LendConfirmRequest extends LendFacadeBaseRequest implements ILogExtend {

    @NotNull(message = "bizSerial不能为空")
    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;
    /**
     * 借款卡编号
     */
    @ApiModelProperty(value = "借款卡Id")
    private String lendCardId;
    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;
    /**
     * 分期
     */
    @NotNull(message = "stage不能为空")
    @Min(1)
    @ApiModelProperty(value = "分期")
    private Integer stage;

    @ApiModelProperty(value = "借款类型，预借款或正式借款「LOAN、PRELOAN」")
    private String lendType;

    /**
     * 借款用途
     */
    @ApiModelProperty(value = "借款用途")
    private String lendPurpose;
    /**
     * 动码场景
     */
    @Deprecated
    @ApiModelProperty(value = "动码场景")
    private String vcodeScene;

    /**
     * 为true时跳过动码验证
     */
    @ApiModelProperty(value = "为true时跳过动码验证")
    private Boolean skipVcode;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     * 借款获取用户数据返回值中获取
     */
    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)\n" +
            "借款获取用户数据返回值中获取")
    private String lendAccountType;

    /**
     * 还款卡id
     */
    @ApiModelProperty(value = "还款卡Id")
    private String repayCardId;


    /**
     * 优惠券
     */
    @ApiModelProperty(value = "优惠券Id")
    private String couponId;

    /**
     * 大字段内容
     */
    @ApiModelProperty(value = "大字段内容")
    private Map<String, Object> extField;

    /**
     * 业务类型标签
     * 如果多个用英文,隔开
     * 枚举 BizTypeTag
     */
    @ApiModelProperty(value = "业务类型标签\n" +
            "如果多个用英文,隔开\n" +
            "枚举 BizTypeTag")
    private String bizTypeTag;

    @ApiModelProperty(value = "订单类型")
    private String orderType;

    /**
     * 是否新借款流程
     */
    @ApiModelProperty(value = "是否新借款流程")
    private boolean newRouteFlag;

    @ApiModelProperty(value = "商户编码")
    private String merchantNo;

    @ApiModelProperty(value = "产品")
    private String product;

    @ApiModelProperty(value = "产品编号")
    private String productCd;

    /**
     * 对公打款相关信息，功能已删除，不支持对公打款
     */
    @Deprecated
    @ApiModelProperty(value = "对公打款标识(默认为false)，功能已删除，不支持对公打款")
    private boolean corporatePaymentFlag;

    /**
     * 对公打款相关信息，功能已删除，不支持对公打款
     */
    @Deprecated
    @ApiModelProperty(value = "对公打款的商户号，功能已删除，不支持对公打款")
    private String corporateMerchantNo;

    /**
     * 对公打款相关信息，功能已删除，不支持对公打款
     */
    @Deprecated
    @ApiModelProperty(value = "对公卡信息（暂时透传，后期需要使用对公打款的商户号映射），若对公打款标识为true，则必传，功能已删除，不支持对公打款")
    private CorporateCardInfoBo corporateCardInfoBo;

    @ApiModelProperty("资方放款模式(断直连tag)")
    private String fundLendMode;


    @ApiModelProperty(value = "借款所在地")
    private String lendLocationLabel;

    @ApiModelProperty("轻资产资金模式 BENEFIT：权益模式 AMC：AMC模式 NORMAL：正常模式")
    private String loanFundMode;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }
}
