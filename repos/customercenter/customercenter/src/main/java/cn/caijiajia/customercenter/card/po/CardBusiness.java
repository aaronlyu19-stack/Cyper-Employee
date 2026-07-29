package cn.caijiajia.customercenter.card.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 卡-业务类型绑定关系表
 * Description: 卡-业务类型绑定关系表
 * Copyright: 数禾科技 Copyright(c) 2024-06-12
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "card_business")
public class CardBusiness {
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
     * 适用业务类型
     */
    private String businessType;
    /**
     * 是否是默认卡
     */
    private Boolean defaultCard;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
}
