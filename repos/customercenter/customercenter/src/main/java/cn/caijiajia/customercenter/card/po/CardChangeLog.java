package cn.caijiajia.customercenter.card.po;

import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * card_change_log 表对应实体
 *
 * @author 黄昊
 * @date 2024/4/29 2:21 PM
 */
@Getter
@Setter
@Table(name = "card_change_log")
public class CardChangeLog {
    /**
     * id
     */
    @Id
    private Long id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 银行卡id
     */
    private String cardId;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 卡类型 CREDIT， DEBI
     */
    private String cardType;

    /**
     * 旧手机号（修改手机号时）
     */
    private String oldMobile;

    /**
     * 新手机号（修改手机号时）
     */
    private String newMobile;

    /**
     * 操作类型{@link CardChangeTypeEnum}
     */
    private String changeType;

    /**
     * 操作来源
     */
    private String changeSource;

    /**
     * 变更状态，部分变成场景需要落入状态
     */
    private String changeStatus;

    /**
     * 变更场景
     */
    private String changeScene;

    /**
     * 变更关联业务流水号
     */
    private String changeSerial;

    /**
     * 当前变更渠道信息
     */
    private String changeChannel;

    /**
     * 变更卡所属资方
     */
    private String assetBank;


    /**
     * 变更卡所属资金包
     */
    private String assetId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 是否设置为资方默认卡
     */
    private Boolean assetDefaultCard;

    /**
     * 是否设置为业务默认卡
     */
    private Boolean businessDefaultCard;

    /**
     * 变更原因/变更失败原因
     */
    private String reason;

    /**
     * created_at
     */
    private Date createdAt;

    /**
     * updated_at
     */
    private Date updatedAt;
}
