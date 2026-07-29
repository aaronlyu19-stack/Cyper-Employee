package cn.caijiajia.customercenter.card.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * card 表对应实体
 *
 * @author 黄昊
 * @date 2024/4/29 2:21 PM
 */
@Getter
@Setter
@Table(name = "card")
public class Card {

    /**
     * 自增主键id
     */
    @Id
    private Long id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 卡uuid
     */
    private String cardId;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * CREDIT， DEBIT
     */
    private String cardType;

    /**
     * 卡账户类型（1类户，2类户）
     */
    private String accountType;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 持有者姓名
     */
    private String name;

    /**
     * 发卡行识别码
     */
    private String cardBin;

    /**
     * 证件号
     */
    private String certificateNo;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 是否属于当前用户
     */
    private Boolean owner;

    /**
     * 信用卡额度
     */
    private Integer creditCardLimit;

    /**
     * 信用卡还款日
     */
    private String creditCardDueDate;

    /**
     * 数据来源
     */
    private String dataSource;

    /**
     * created_at
     */
    private Date createdAt;

    /**
     * updated_at
     */
    private Date updatedAt;
}
