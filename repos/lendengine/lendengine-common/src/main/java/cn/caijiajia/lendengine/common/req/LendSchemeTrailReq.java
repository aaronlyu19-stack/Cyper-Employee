package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:23
 * @Description:
 */
@Data
@ApiModel("借款试算请求")
public class LendSchemeTrailReq extends LendBaseReq implements ILogExtend {
    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款方产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为null")
    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;
    /**
     * 分期
     */
    @NotNull(message = "stage不能为null")
    @ApiModelProperty(value = "分期")
    private Integer stage;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     * 借款获取用户数据返回值中获取
     */
    @Deprecated
    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
    private String lendAccountType;
    /**
     * 优惠券
     */
    @ApiModelProperty(value = "优惠券")
    private String couponId;

    /**
     * 业务类型标签
     * 如果多个用英文,隔开
     * 枚举 BizTypeTag
     */
    @ApiModelProperty(value = "业务类型标签\n" +
            "如果多个用英文,隔开\n" +
            "枚举 BizTypeTag")
    private String bizTypeTag;

    /**
     * 新流程标示
     */
    @ApiModelProperty(value = "新流程标示")
    private String token;

    /**
     * 借款卡id
     */
    @ApiModelProperty(value = "借款卡id")
    private String lendCardId;

    /**
     * 还款卡id
     */
    @ApiModelProperty(value = "还款卡id")
    private String repayCardId;

    /**
     * 试算原因
     */
    @ApiModelProperty(value = "试算原因")
    private String TrailReason;

    /**
     * 借款类型
     */
    @ApiModelProperty(value = "借款类型")
    private String lendTypeCode;

    /**
     * 试算方式 EQUAL_PRINCIPAL_AND_FEE("等额本息"),EQUAL_PRINCIPAL_AND_EQUAL_FEE("等本等息")
     */
    @ApiModelProperty(value = "试算方式 EQUAL_PRINCIPAL_AND_FEE(\"等额本息\"),EQUAL_PRINCIPAL_AND_EQUAL_FEE(\"等本等息\")")
    private String calculationMethod;

    /**
     * 年化利率
     */
    @ApiModelProperty(value = "年化利率")
    private BigDecimal feeRate;

    /**
     * 新流程对接，应避免使用此字段
     * @see #getProductCd()
     */
    @Deprecated
    @ApiModelProperty(value = "产品，新流程对接，应避免使用此字段，请使用 #getProductCd()")
    private String product;
    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;
    /**
     * 还款试算计算途径
     * 取值参见:{@link cn.caijiajia.lendengine.common.constant.RepayPlanWay}
     */
    @ApiModelProperty(value = "还款试算计算途径,当lendType='LIGHT_PROLOAN'时该参数有意义")
    private String repayPlanWay;

    /**
     * 周期间隔数
     */
    @ApiModelProperty(value = "周期间隔数")
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    @ApiModelProperty(value = "周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D")
    private String cycleType;

    /**
     * 用户使用端是否支持权益流程
     */
    @ApiModelProperty(value = "用户使用端是否支持权益流程")
    private Boolean supportEquity;

    @ApiModelProperty(value = "是否已使用权益")
    private Boolean hasUsedEquity;

    @ApiModelProperty(value = "是否能使用权益")
    private Boolean canUseEquity;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map=LendengineCommonUtils.assemblingLogExtend(this);
        map.put("lendType", TradeUtils.nvl(lendTypeCode,"LOAN"));
        return map;
    }

}
