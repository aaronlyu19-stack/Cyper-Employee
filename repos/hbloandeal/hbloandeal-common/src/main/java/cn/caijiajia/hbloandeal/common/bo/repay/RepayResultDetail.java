package cn.caijiajia.hbloandeal.common.bo.repay;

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
public class RepayResultDetail {

    /** 提前结清微信弹窗主标题*/
    private String primaryTitleMarkDown;

    /** 提前结清微信弹窗副标题*/
    private String secondaryTitleMarkDown;

    private RepayResultInfo repayResultInfo;

    /** 处理中状态banner*/
    private EarlySettleResultBanner processingDeductInfo;

    /** 还款成功banner*/
    private EarlySettleResultBanner successDeductInfo;

    //微信还款是否弹框提示
    private boolean weChatShowTip = false;

    private boolean repayAny = false;
}
