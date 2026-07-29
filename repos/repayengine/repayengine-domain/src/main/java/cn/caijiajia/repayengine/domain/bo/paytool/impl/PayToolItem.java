package cn.caijiajia.repayengine.domain.bo.paytool.impl;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.IPayTool;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-08-02 14:14
 * @author：lujie
 */


/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PayToolItem implements IPayTool {

    /**
     * 用户 ID
     */
    private String uid;
    /**
     * 支付方式
     */
    private PayType payType;
    /**
     * (剩余)应付金额
     */
    private Integer payableAmount;
    /**
     * (累计)实付金额
     */
    private Integer payedAmount;

    /**
     * 本次支付金额
     */
    private Integer payAmount;

    /**
     * 支付工具可用支付额度
     */
    private Integer limitedAmount;
    /**
     * 支付凭证号
     * DEBIT_CARD: cardId
     * WECHAT_PAY: bizSerial
     * OVER_PAY:accountNo
     */
    private String payInstrumentNo;
    /**
     * 支付凭证号
     * DEBIT_CARD: cardNo
     * WECHAT_PAY: bizSerial
     */
    private String payNo;

    /**
     * 银行卡开卡行
     */
    private String bankName;

    /**
     * 新流程微信支付透传参数
     */
    private PayToolItem.WeChatPayParams weChatParams;

    private Map<String, String> extInfoMap;
    public Map<String, String> fetchExtInfoMap() {
        if (extInfoMap == null) {
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Deprecated
    public static class WeChatPayParams {
        @ApiModelProperty("subject")
        private String subject;
        @ApiModelProperty("body")
        private String body;
        @ApiModelProperty("clientIp")
        private String clientIp;
        @ApiModelProperty("交易类型，目前使用在微信小程序拉起微信支付sdk，此字段上送请慎重")
        private String tradeType;
        @ApiModelProperty("用户标识, trade_type=JSAPI，此参数必传，用户在商户appid下的唯一标识")
        private String openid;
        @ApiModelProperty("业务编码")
        private String bizCode;
        @ApiModelProperty("是否是打包还款")
        private boolean packed;

    }

    /**
     * 构造支付工具
     *
     * @param amount
     * @return
     */
    @Override
    public PayToolItem buildPayTool(Integer amount) {
        return null;
    }

    /**
     * 获取支付方式号，不同的支付工具返回的可能不一样
     * 如：
     * 1. 银行卡支付：cardNo
     * 2. 微信支付：bizSerial
     * 3. 溢缴款支付：溢缴款账户
     *
     * @return
     */
    @Override
    public String getPayToolNo() {
        return null;
    }

    /**
     * 获取(本次)支付金额
     *
     * @return
     */
    @Override
    public Integer getPayAmount() {
        return this.payAmount;
    }
}
