package cn.caijiajia.customercenter.base.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 卡信息
 *
 * @author 黄昊
 * @date 2024/5/14 3:01 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {


    /**
     * 自增主键id
     */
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
     * 信用卡额度
     */
    private Integer creditCardLimit;

    /**
     * 信用卡还款日
     */
    private String creditCardDueDate;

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
