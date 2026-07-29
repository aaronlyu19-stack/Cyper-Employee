package cn.caijiajia.customercenter.card.po;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 卡-渠道绑定关系
 * Description: 卡-渠道绑定关系
 * Copyright: 数禾科技 Copyright(c) 2024-06-12
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "card_channel")
public class CardChannel {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 银行卡id
     */
    private String cardId;
    /**
     * 绑定渠道
     */
    private String bindChannel;
    /**
     * 是否是默认卡
     */
    private Boolean defaultCard;
    /**
     * 是否有效
     */
    private Boolean valid;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
}
