package cn.caijiajia.hbloandeal.bo.card;

import cn.caijiajia.card.common.constant.CardType;
import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午5:58 2018/2/1
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardQueryBo {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 无缝模式传递TOKEN
     */
    private String token;

    /**
     * 借还详情查询卡列表需要orderNo
     */
    private String orderNo;

    /**
     * 卡的状态 0:表示不删除 1:表示删除 null:表示查全部
     */
    private Integer delFlag;

    /**
     * 结果引用
     */
    private CardQueryResultBo resultBo = new CardQueryResultBo();

    //V2版本查询储蓄卡列表用
    private String bank;
    private String assetId;
    private CardType cardType;

    private String productType;

    /**
     * 查询卡列表场景
     */
    private String queryScene;

}
