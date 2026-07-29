package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author 黄昊
 * @date 2024/6/24 5:19 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "card")
public class OriginalCard implements ISynData {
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
    private Boolean bindStatus;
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
