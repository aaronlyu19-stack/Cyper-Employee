package cn.caijiajia.customercenter.card.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author 黄昊
 * @date 2024/5/9 9:45 AM
 */
@Getter
@Setter
@Table(name = "card_bind_relation")
public class CardBindRelation {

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
     * 绑定资方
     */
    private String assetBank;
    /**
     * 绑定资方对应资金包
     */
    private String assetId;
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
