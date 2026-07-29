package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayeeAccountTypeEnum;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import lombok.Getter;
import lombok.Setter;

/**
 * 代付交易收款人信息
 */
@Setter
@Getter
public class MerchPayPayeeInfo {

    /**
     * 卡类型
     */
    private CardTypeEnum payeeCardType;

    /**
     * 收款卡账号类型
     */
    private PayeeAccountTypeEnum payeeAccountTypeEnum;

    /**
     * 收款人姓名
     */
    private String payeeName;

    /**
     * 收款人卡号
     */
    private String payeeCardNo;

    /**
     * 卡bin信息
     */
    private CardBinBo cardBinBoFullParam;

    /**
     * 收款人银行名称
     */
    private String payeeBankName;

    /**
     * 支付渠道银行名称
     */
    private String thirdPartyChannelPayeeBankNameFullParam;

    /**
     * 支付渠道银行编码
     */
    private String thirdPartyChannelPayeeBankCodeFullParam;

    /**
     * 收款人银行名称
     */
    private String payeeBankFullname;

    /**
     * 收方开户行
     */
    private String payeeBankAssociatedCode;

    /**
     * 收方行地址
     */
    private String payeeBankAddress;

    /**
     * 收方省份
     */
    private String payeeProvince;

    /**
     * 收方城市
     */
    private String payeeCity;

    /**
     * 微信支付 openId
     */
    private String openId;

    /**
     * 收款银行编码,CMB:招商银行,参考银行编码附录,线下提供
     */
    private String payeeBankType;

}
