package cn.caijiajia.lendengine.service.querycard;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiangweifeng
 * @date
 * @desc 用于查询卡信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardQueryInput {

    /**
     * 用户UID
     **/
    private String uid;

    /**
     * 业务类型（余额代偿，现金贷）
     */
    private BizTypeCode bizType;

    /**
     * bank
     */
    private BankEnum assetBank;

    /**
     * assetId
     */
    private String assetProductId;

    /**
     * 卡类型(不传,则全部取出)
     */
    private CardType cardType;

    private String lendSource;

}
