package cn.caijiajia.payment.client.wrapper.card;

import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * 调用外部系统查询卡bin结果的包装类
 *
 * @version 1.0.0
 * @date 2021/10/12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardBinWrapper {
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
     * 宝付渠道需要的银行简称，目前卡系统维护
     */
    private String baofuBankShort;

    /**
     * 超级网银银行名称
     */
    private String superNetBankName;

    /**
     * 超级网银银行标识
     */
    private String superNetBankNo;


    /**
     * 将卡系统返回的卡bin对象转为包装类
     *
     * @param cardBinVo
     * @return
     */
    public static CardBinWrapper convert(CardBinVo cardBinVo) {
        if (cardBinVo != null && StringUtils.isNotBlank(cardBinVo.getCardBin())) {
            CardBinWrapper cardbinWrapper = new CardBinWrapper();
            cardbinWrapper.setCardBin(cardBinVo.getCardBin());
            cardbinWrapper.setCardType(cardBinVo.getCardType().name());
            cardbinWrapper.setCardNoLength(cardBinVo.getLength());
            cardbinWrapper.setBankCode(cardBinVo.getUnipayBankCode());
            cardbinWrapper.setBankName(cardBinVo.getBankName());
            cardbinWrapper.setBaofuBankShort(cardBinVo.getBaofuBankCode());
            cardbinWrapper.setSuperNetBankName(cardBinVo.getSupernetBankCode());
            cardbinWrapper.setSuperNetBankNo(cardBinVo.getSupernetBankNo());
            return cardbinWrapper;
        }
        return null;
    }

    public static CardBinBo convert(CardBinWrapper cardBinWrapper) {
        if (cardBinWrapper != null && StringUtils.isNotBlank(cardBinWrapper.getCardBin())) {
            CardBinBo cardBinBo = new CardBinBo();
            cardBinBo.setCardBin(cardBinWrapper.getCardBin());
            cardBinBo.setCardType(cardBinWrapper.getCardType());
            cardBinBo.setLength(cardBinWrapper.getCardNoLength());
            cardBinBo.setBankName(cardBinWrapper.getBankName());
            cardBinBo.setBankCode(cardBinWrapper.getBankCode());
            cardBinBo.setUnipayBankCode(cardBinWrapper.getBankCode());
            cardBinBo.setSuperNetBankCode(cardBinWrapper.getSuperNetBankName());
            cardBinBo.setSuperNetBankNo(cardBinWrapper.getSuperNetBankNo());
            cardBinBo.setBaofuBankCode(cardBinWrapper.getBaofuBankShort());
            return cardBinBo;
        }
        return null;
    }
}
