package cn.caijiajia.channelcore.service.bo.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 银行卡Bin信息
 *
 * @author shaowei.duan
 * @date 2025/7/7
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class CardBinInfoBo {
    /**
     * 银行卡Bin
     * 例如：01020344
     */
    private String cardBin;
    /**
     * 银行卡类型
     * CREDIT：信用卡，DEBIT：储蓄卡
     */
    private String cardType;
    /**
     * 银行卡长度
     * 例如：16
     */
    private int cardNoLength;
    /**
     * 银行编号
     * 例如：010203
     */
    private String bankCode;
    /**
     * 银行名称
     * 例如：中国工商银行
     */
    private String bankName;
    /**
     * 银行简称
     * 例如：ICBC
     */
    private String bankShortName;
    /**
     * 银行缩写编码
     * 例如：ICBC
     */
    private String bankAbbr;
}
