package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/9
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoBean {
    /**
     * 银行卡id
     */
    private String cardId;
    /**
     * 卡号前四位
     */
    private String cardStartNo;
    /**
     * 卡号后四位
     */
    private String cardNoShort;
    /**
     * 银行编码
     */
    private String bankNo;
    /**
     * 银行卡类型
     */
    private String cardType;
    /**
     * 手机号码
     */
    private String phone;
    /**
     *
     */
    private String bankName;
}
