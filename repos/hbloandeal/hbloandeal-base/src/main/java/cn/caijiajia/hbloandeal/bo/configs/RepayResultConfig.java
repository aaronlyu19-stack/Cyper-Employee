package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.common.bo.ItemVo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultConfig {

    private ProcessingDeductResult processingDeductResult;

    private SuccessDeductResult successDeductResult;

    private CashBackResult cashBackResult;

    private ItemVo repayAmountItem;

    private ItemVo orderCount;

    private ItemVo repayCard;

    private ItemVo repayWithCard;

    private ItemVo repayWay;

    private ItemVo primaryTitle;

    private ItemVo secondaryTitle;

    private String rebateDesc;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessingDeductResult {

        private EarlySettleResultBanner processingBannerInfo;

        private ItemVo processingRepayAmountItem;

        private ItemVo processingAmountDefaultItem;

        private ItemVo processingActualAmountItem;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuccessDeductResult {

        private EarlySettleResultBanner successBannerInfo;

        private ItemVo successRepayAmountItem;

        private ItemVo successRebateAmountItem;

        private ItemVo successDeductAmountItem;

        private ItemVo successActualAmountItem;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CashBackResult {

        private EarlySettleResultBanner cashBackBannerInfo;

        private ItemVo cashBackAmountDefaultItem;

    }
}
