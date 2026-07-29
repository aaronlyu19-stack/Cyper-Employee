package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:15
 **/
public enum BankTypeEnum {

    FundOrShuHeBindCardSupportedBank("FundOrShuHeBindCardSupportedBank", "资方/数禾绑定储蓄卡支持银行列表"),
    BfbOneClickBindCardSupportedBank("BfbOneClickBindCardSupportedBank", "百付宝一键绑定储蓄卡支持银行列表");

    @Getter
    private String code;

    @Getter
    private String caption;

    BankTypeEnum(String type, String caption) {
        this.code = type;
        this.caption = caption;
    }

}
