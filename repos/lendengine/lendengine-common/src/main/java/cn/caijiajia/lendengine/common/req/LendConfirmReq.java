package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.bo.CorporateCardInfoBo;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @Auther houjun
 * @Date 2018/6/8 14:58
 * @Description
 */
@Data
@ApiModel("借款确认请求")
public class LendConfirmReq extends LendBaseReq implements ILogExtend {

    @ApiModelProperty(value = "业务流水号")
    @NotNull(message = "bizSerial不能为空")
    private String bizSerial;

    /**
     * 借款卡编号
     */
    @ApiModelProperty(value = "借款卡id")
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
    @ApiModelProperty(value = "借款金额")
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    private Integer lendAmount;
    /**
     * 分期
     */
    @ApiModelProperty(value = "分期")
    @NotNull(message = "stage不能为空")
    @Min(1)
    private Integer stage;

    @ApiModelProperty(value = "借款类型，预借款或正式借款「LOAN、PRELOAN」")
    private String lendType;

    /**
     * 动码
     */
    @ApiModelProperty(value = "动码")
    private String vcode;
    /**
     * 动码序列号
     */
    @ApiModelProperty(value = "动码序列号")
    private String vcodeSeqNo;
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
    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
    private String lendAccountType;

    /**
     * 还款卡id
     */
    @ApiModelProperty(value = "还款卡id")
    private String repayCardId;


    /**
     * 优惠券
     */
    @ApiModelProperty(value = "优惠券id")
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
    @ApiModelProperty(value = "业务类型标签，" +
            "如果多个用英文,隔开，" +
            "枚举 BizTypeTag")
    private String bizTypeTag;

    @ApiModelProperty(value = "传入NORMAL")
    private String orderType;

    /**
     * 是否新借款流程
     */
    @ApiModelProperty(value = "是否新借款流程")
    private boolean newRouteFlag;

    @ApiModelProperty(value = "商户代码")
    private String merchantNo;

    @ApiModelProperty(value = "产品类型")
    private String product;
    /**
     * 参考 LendRouteVersionEnum
     */
    @ApiModelProperty(value = "路由版本")
    private String routeVersion;

    @ApiModelProperty(value = "对公打款标识(默认为false)")
    private boolean corporatePaymentFlag;

    @ApiModelProperty(value = "对公打款的商户号")
    private String corporateMerchantNo;

    @ApiModelProperty(value = "对公卡信息（暂时透传，后期需要使用对公打款的商户号映射），若对公打款标识为true，则必传")
    private CorporateCardInfoBo corporateCardInfoBo;

    /**
     * 周期间隔数
     */
    @ApiModelProperty(value = "周期间隔数")
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，
     * cycleInterval 和 cycleType 都传值时生效
     */
    @ApiModelProperty(value = "周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 和 cycleType 都传值时生效")
    private String cycleType;

    @ApiModelProperty("资方放款模式(断直连tag)")
    private String fundLendMode;

    @ApiModelProperty(value = "用户使用端是否支持权益流程")
    private Boolean supportEquity = false;

    @ApiModelProperty(value = "是否可以使用权益")
    private Boolean canUseEquity = false;

    @ApiModelProperty(value = "是否已使用权益")
    private Boolean hasUsedEquity = false;

    @ApiModelProperty(value = "权益产品编码")
    private String equityProductCd;

    @ApiModelProperty(value = "权益token")
    private String equityToken;

    @ApiModelProperty(value = "曝光的权益类型：使用了权益时，默认为权益；如果路出了会员必传")
    private String exposeEquityProductClass;

    @ApiModelProperty(value = "权益开通场景所在资源位")
    private String sceneType;

    @ApiModelProperty(value = "借款所在地")
    private String lendLocationLabel;

    @ApiModelProperty("轻资产资金模式 BENEFIT：权益模式 AMC：AMC模式 NORMAL：正常模式")
    private String loanFundMode;

    /**
     * 支持路由的资金列表（即「大列表」）assetId 列表（REQ-34839 息费明细改造）。
     * 前端/HBLD 从试算响应 routableFundList 取数后回传；放款轮询仅允许「支持路由的资金列表 ∪ {ZYB}」内资金包参与。
     * 为空则轮询不做白名单过滤（降级，行为同现状）。
     */
    @ApiModelProperty(value = "支持路由的资金列表assetId列表（用于放款轮询白名单过滤，为空则不过滤）")
    private List<String> routableFundList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = LendengineCommonUtils.assemblingLogExtend(this);
        map.put("lendType", lendType);
        return map;
    }
}
