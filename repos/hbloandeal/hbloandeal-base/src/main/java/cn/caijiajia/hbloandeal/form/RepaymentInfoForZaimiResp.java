package cn.caijiajia.hbloandeal.form;

import lombok.*;

import java.util.List;

/**
 * RepaymentInfoForZaimiResp -
 *
 * @author: huang_jiangling
 * @date: 2020/1/7
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentInfoForZaimiResp {

    private String orderNo;
    private Integer stageTotal;
    private String statusTitle;
    private String lendingInstitute;
    private String merchant;
    private String refundMoney;
    private String partnerOrderDesp;
    private String partnerOrderUrl;
    private String title;
    private String statusDesp;
    private Integer repaidStage;
    private String yxExceedTotal;
    private String exceedTotal;
    private List<String> availableThirdPay;
    private String status;
    private String promptTitle;
    private String prompt;
    private String subheading;

    private List<StagePlan> stagePlanList;
    private List<Info> info;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan {
        private String amount;
        private String fine;
        private String interest;
        private Boolean isExpired;
        private Boolean isPayOff;
        private Boolean lock;
        private String principal;
        private String repaymentDate;
        private String stage;
        private String stagePlanNo;
        private String stageStr;
        private List<Info> subheadings;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Info {
        private String title;
        private String value;
    }
}
