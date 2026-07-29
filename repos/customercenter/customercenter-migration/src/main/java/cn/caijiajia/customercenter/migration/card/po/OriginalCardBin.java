package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title:
 * Description:
 * Copyright: 数禾科技 Copyright(c) 2024-06-24
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "card_bin")
public class OriginalCardBin implements ISynData {

    /**
     * 卡bin
     */
    @Id
    private String cardBin;
    /**
     *  长度
     */
    @Id
    private Integer length;
    /**
     * 卡name
     */
    private String cardName;
    /**
     * 卡类型
     */
    private String cardType;
    /**
     * 银行名
     */
    private String bankName;
    /**
     * 银行code
     */
    private String unipayBankCode;
    /**
     * fundtt银行code
     */
    private String fundttBankCode;
    /**
     * 宝付银行code
     */
    private String baofuBankCode;
    /**
     * supernet银行code
     */
    private String supernetBankCode;
    /**
     * supernet银行no
     */
    private String supernetBankNo;
    /**
     * 是否有效
     */
    private Boolean valid;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 来源（system：系统，paymentengine：支付引擎）
     */
    private String source;

    @Override
    public Object getId() {
        return cardBin + "_" + length + "_" + cardType;
    }

    @Override
    public String getUid() {
        return cardBin;
    }
}
