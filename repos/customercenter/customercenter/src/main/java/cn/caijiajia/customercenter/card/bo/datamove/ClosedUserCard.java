package cn.caijiajia.customercenter.card.bo.datamove;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.util.Date;

/**
 * 数据迁移-注销卡
 *
 * @author 黄昊
 * @date 2024/6/25 5:08 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClosedUserCard {

    /**
     * 卡uuid
     */
    @Id
    private Integer id;
    /**
     * cardid
     */
    private String cardId;
    /**
     * CREDIT, DEBIT
     */
    private String cardType;
    /**
     * cardno
     */
    private String cardNo;
    /**
     * uid
     */
    private String uid;
    /**
     * mobile
     */
    private String mobile;
    /**
     * 1 - 绑定，0 - 未绑定／已解绑test2
     */
    private Integer bindStatus;
    /**
     * functions
     */
    private Long functions;
    /**
     * cardbin
     */
    private String cardBin;
    /**
     * 限额
     */
    private Integer creditcardLimit;
    /**
     * 过期时间
     */
    private String creditcardDueDate;
    /**
     * 图片
     */
    private String cardPic;
    /**
     * appname
     */
    private String fromAppName;
    /**
     * cardid
     */
    private String fundttCardId;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
