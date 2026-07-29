package cn.caijiajia.paymentengine.wrapper.card;

import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;

/**
 * 调用外部系统查询卡bin结果的包装类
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
     * 银行名称简称
     */
    private String bankShortName;

    /**
     * 银行名称缩写
     */
    private String bankAbbr;


    /**
     * 将卡系统返回的卡bin对象转为包装类
     * @param cardBinVo
     * @return
     */
    public static CardBinWrapper convert(CardBinVo cardBinVo){
        if (cardBinVo != null && StringUtils.isNotBlank(cardBinVo.getCardBin())) {
            CardBinWrapper cardbinCardBinWrapper = new CardBinWrapper();
            cardbinCardBinWrapper.setCardBin(cardBinVo.getCardBin());
            cardbinCardBinWrapper.setCardType(cardBinVo.getCardType().name());
            cardbinCardBinWrapper.setCardNoLength(cardBinVo.getLength());
            cardbinCardBinWrapper.setBankCode(cardBinVo.getUnipayBankCode());
            cardbinCardBinWrapper.setBankName(cardBinVo.getSupernetBankCode());
            cardbinCardBinWrapper.setBankShortName(cardBinVo.getBankName());
            cardbinCardBinWrapper.setBankAbbr(cardBinVo.getBaofuBankCode());
            return cardbinCardBinWrapper;
        }
        return null;
    }

    public static CardBinBo convert(CardBinWrapper cardBinWrapper){
        if(cardBinWrapper != null && StringUtils.isNotBlank(cardBinWrapper.getCardBin())){
            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(cardBinWrapper,CardBinBo.class);
        }
        return null;
    }


}
