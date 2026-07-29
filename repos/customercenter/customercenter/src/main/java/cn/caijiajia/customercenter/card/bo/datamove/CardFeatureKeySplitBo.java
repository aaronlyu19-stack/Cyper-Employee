package cn.caijiajia.customercenter.card.bo.datamove;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * FeatureKey 分割信息
 *
 * @author 黄昊
 * @date 2024/6/27 1:43 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardFeatureKeySplitBo {

    /**
     * cardid
     */
    private String cardId;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 资方bank
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 是否默认卡
     */
    private Boolean defaultCard;

    /**
     * 是否是业务绑定关系
     */
    private Boolean businessBindRelation;

    /**
     * 是否是资方绑定关系
     */
    private Boolean assetBindRelation;
}
