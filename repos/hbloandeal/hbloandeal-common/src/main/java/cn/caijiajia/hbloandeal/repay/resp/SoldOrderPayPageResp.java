package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

import java.util.List;

/**
 * 支付页（银行卡选择）返回
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldOrderPayPageResp {

    /**
     * 受让方机构名称（页面展示用）
     */
    private String soldTo;

    /**
     * 受让方机构 Code（提交时传入）
     */
    private String soldToCode;

    /**
     * 最低还款金额（分），从配置中心获取（默认 100 即 1 元）
     */
    private Integer minRepayAmount;

    /**
     * 页面底部提示
     */
    private String repayAmountTip;

    /**
     * true，进入页面输入框默认激活态
     */
    private Boolean inputActivated;

    /**
     * 银行卡列表（含限额信息、可用标记、默认选中标记）
     */
    private List<CardBriefResp> cardList;
}
