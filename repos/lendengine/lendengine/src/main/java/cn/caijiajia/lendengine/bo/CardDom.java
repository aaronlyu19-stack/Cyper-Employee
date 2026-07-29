package cn.caijiajia.lendengine.bo;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 14:21
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDom {

    /**
     * 卡Id
     */
    private String cardId;

    /**
     * 卡代码
     */
    private String bankCode;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 卡号（脱敏）
     */
    private String cardNo;

    /**
     * 短卡号(卡号后四位)
     */
    private String shortCardNo;

    /**
     * 卡类型
     */
    private CardType cardType;

    /**
     * 是否默认卡
     */
    private Boolean isDefault;

    /**
     * 是否可用
     */
    private BankSupportCode bankSupportCode;

    /**
     * 卡绑定时间
     */
    private Date createdAt;

    /**
     * 卡修改时间
     */
    private Date updatedAt;

//    /**
//     * 卡Logo
//     */
//    private String cardLogo;

}
