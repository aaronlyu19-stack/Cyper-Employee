package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

/**
 * 银行卡简要信息（出让还款支付页专用）
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardBriefResp {

    /**
     * 银行卡ID
     */
    private String cardId;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行图标URL
     */
    private String bankIcon;

    /**
     * 卡号后四位
     */
    private String cardNoTail;

    /**
     * 限额提醒文案，如"单笔最高50000.00元"
     */
    private String maxLimitMsg;

    /**
     * 限额说明详情
     */
    private String limitDesc;

    /**
     * 是否可用（基于限额与还款金额对比）
     */
    private Boolean available;

    /**
     * 是否默认选中
     */
    private Boolean defaultSelected;
}
