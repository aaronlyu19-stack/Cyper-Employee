package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:19
 * @Description:
 */
@Data
public class UserCardBo {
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
}
