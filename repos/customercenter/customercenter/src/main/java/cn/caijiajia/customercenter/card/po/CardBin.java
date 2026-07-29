package cn.caijiajia.customercenter.card.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * card_bin 表对应实体
 *
 * @author 黄昊
 * @date 2024/4/29 2:21 PM
 */
@Getter
@Setter
@Table(name = "card_bin")
public class CardBin {

    /**
     * id
     */
    @Id
    private Long id;

    /**
     * 发卡行识别码
     */
    private String cardBin;

    /**
     * 卡号长度
     */
    private Integer length;

    /**
     * 卡名(eg.中银JCB卡金卡)
     */
    private String cardName;

    /**
     * 卡类型 CREDIT， DEBI
     */
    private String cardType;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银联银行代码
     */
    private String unipayBankCode;

    /**
     * 银行英文简称
     */
    private String baofuBankCode;

    /**
     * 总行英文简称
     */
    private String supernetBankCode;

    /**
     * 总行行号
     */
    private String supernetBankNo;

    /**
     * created_at
     */
    private Date createdAt;

    /**
     * updated_at
     */
    private Date updatedAt;

    /**
     * 是否有效（1：有效，0：无效）
     */
    private Integer valid;

    /**
     * 来源（system：系统，paymentengine：支付引擎）
     */
    private String dataSource;
}
