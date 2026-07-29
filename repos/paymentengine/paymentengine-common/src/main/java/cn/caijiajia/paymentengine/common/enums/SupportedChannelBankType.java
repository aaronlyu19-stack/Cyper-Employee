package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:15
 **/
public enum SupportedChannelBankType {

    FundOrShuHeBindCardSupportedBank("FundOrShuHeBindCardSupportedBank", "资方/数禾绑卡支持银行列表"),
    BfbOneClickBindCardSupportedBank("BfbOneClickBindCardSupportedBank", "百付宝一键绑卡支持银行列表");

    @Getter
    private String code;

    @Getter
    private String caption;

    SupportedChannelBankType(String type, String caption) {
        this.code = type;
        this.caption = caption;
    }

}
