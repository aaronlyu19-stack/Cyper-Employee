package cn.caijiajia.hbloandeal.lend.v4;

import lombok.*;

/**
 * 借款优惠券栏位信息展示
 *
 * @author: gyk
 * @date: 2023/03/27
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponLendConfigBo {

    private String noCouponMessage;

    private String noAvailableCouponMessage;

    private String countCouponMessage;

    private String awaitingSelectMessage;

    private String toUseMessage;

    private String discountsMessage;

    private String bestDiscountsMessage;

    private String noUseMessage;

    private String vipCornerMark;

    private String firstLoanCornerMark;

    // 会员优惠券引导文案
    private String vipGuideText;

    // X 天后到期
    private String dueDateText;

    // 今日到期
    private String dueTodayText;

    // 权益卡券角标文案
    private String equityCornerMark;
}
