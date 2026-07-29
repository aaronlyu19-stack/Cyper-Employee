package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * @author shehong
 * @date 2019/12/7
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPaySubmitBo {

    /** 微信弹窗主标题*/
    private String primaryTitleMarkDown;

    /** 提前结清微信弹窗副标题*/
    private String secondaryTitleMarkDown;

    private String repayAmountItemKey;

    private String repayAmountItemContent;

    //减免
    private String breakAmountItemKey;

    private String breakAmountItemContent;

    private String defaultBreakAmountItemContent;

    //返现
    private String cashBackItemKey;

    private String cashBackItemContent;

    private String realRepayItemKey;

    private String realRepayItemContent;

    private String orderItemKey;

    private String orderItemContent;
}
