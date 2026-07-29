package cn.caijiajia.customercenter.card.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 协议生成记录
 *
 * @author 黄昊
 * @date 2024/5/31 9:45 AM
 */
@Getter
@Setter
@Table(name = "card_sign_contract_log")
public class CardSignContractLog {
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
     * 银行卡号
     */
    private String cardNo;
    /**
     * 协议流水号
     */
    private String contractSerial;
    /**
     * 协议名称
     */
    private String contractName;
    /**
     * 协议模板版本
     */
    private String contractVersion;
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
