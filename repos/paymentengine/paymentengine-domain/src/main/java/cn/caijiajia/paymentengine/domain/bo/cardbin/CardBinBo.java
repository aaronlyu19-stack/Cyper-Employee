package cn.caijiajia.paymentengine.domain.bo.cardbin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡bin信息
 * @version 1.0.0
 * @date 2021/10/11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardBinBo {

    /**
     * 卡bin
     */
    private String cardBin;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 卡号长度
     */
    private int cardNoLength;

    /**
     * 发卡行编号
     */
    private String bankCode;

    /**
     * 发卡行名称
     */
    private String bankName;

    /**
     * 银行名称简称
     */
    private String bankShortName;

    /**
     * 银行名称缩写
     */
    private String bankAbbr;

}
