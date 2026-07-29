package cn.caijiajia.customercenter.migration.bo.card;

import cn.caijiajia.card.common.constant.CardTransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 原card 对象，copy过来对数使用
 *
 * @author 黄昊
 * @date 2024/8/30 9:59 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindRecordBo {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 操作类型
     */
    private CardTransType transType;
    /**
     * 操作的渠道
     */
    private String transDetails;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 创建时间
     */
    private Date createdAt;

}
