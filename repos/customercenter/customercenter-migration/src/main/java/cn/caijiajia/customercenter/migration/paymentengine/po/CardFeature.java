package cn.caijiajia.customercenter.migration.paymentengine.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author 黄昊
 * @date 2024/6/27 9:42 AM
 */
@Getter
@Setter
@Table(name = "card_feature")
public class CardFeature implements ISynData {

    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * uid
     */
    private String uid;
    /**
     * 银行卡ID
     */
    private String cardId;
    /**
     * 特征KEY
     */
    private String featureKey;
    /**
     * 特征VALUE
     */
    private String featureValue;
    /**
     * 特征优先级
     */
    private Integer featureLevel;
    /**
     * 扩展信息
     */
    private String extInfo;
    /**
     * 版本控制
     */
    private Integer edition;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

}
