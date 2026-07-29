package cn.caijiajia.hbloandeal.bo.repay;

import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * @author chencheng
 * @date 2018/3/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCheckBo {

    private List<String> repaymentList;

    private String repaymentType;

    private Integer totalAmount;

    private List<CardBriefResp> cards;

    /**
     * 还款订单对应的放款渠道
     */
    private Set<String> banks;

    /**
     * 是否有轻资产
     */
    private boolean haveOut;
    /**
     * 添加新储蓄卡话术
     */
    private String addDebitCardTip;

    /**
     * 轻资产放款方
     **/
    private String bank;

    private String assetId;
}
