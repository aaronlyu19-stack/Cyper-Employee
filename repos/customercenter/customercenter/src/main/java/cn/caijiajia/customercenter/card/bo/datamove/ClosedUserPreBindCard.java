package cn.caijiajia.customercenter.card.bo.datamove;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.util.Date;

/**
 * 数据迁移-注销预绑卡
 *
 * @author 黄昊
 * @date 2024/6/25 5:09 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClosedUserPreBindCard {

    /**
     * id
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
     * 1 - 绑定，0 - 未绑定／已解绑
     */
    private Integer bindStatus;
    /**
     * 限额
     */
    private Integer creditcardLimit;
    /**
     * 过期日期
     */
    private String creditcardDueDate;
    /**
     * 卡bin
     */
    private String cardBin;
    /**
     * 所有者姓名
     */
    private String ownerName;
    /**
     * 所有者ID
     */
    private String ownerId;
    /**
     * 类型
     */
    private Integer ownerIdType;
    /**
     * app name
     */
    private String fromAppName;
    /**
     * 前端公共参数
     */
    private String commonParam;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
