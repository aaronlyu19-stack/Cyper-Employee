package cn.caijiajia.feecalculator.common.req;

import cn.caijiajia.feecalculator.common.bo.*;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendingTrialReq {

    /**
     * 请求流水号
     */
    private String reqSerial;
    /**
     * uid
     */
    private String uid;

    private Coupon coupon;

    private List<LendingTrial> lendingTrials;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendingTrial{
        /**
         * 算息方式(CalculationMethodEnum枚举值)
         */
        @NotNull
        private CalculationMethodEnum type;

        @ApiModelProperty("借款日期")
        private Date lendDate;

        @ApiModelProperty("月末放款日配置")
        private MonthEndConfig monthEndConfig;

        /**
         * 轻资产
         */
        private SyncWithBank syncWithBank;

        /**
         * EqualPrincipalAndEqualFee
         */
        private EqualPrincipalAndEqualFee equalPrincipalAndEqualFee;

        /**
         * EqualPrincipalAndFeeByDay
         */
        private EqualPrincipalAndFeeByDay equalPrincipalAndFeeByDay;

        /**
         * SyncWithBankAndWarrantyFee
         */
        private SyncWithBankAndWarrantyFee syncWithBankAndWarrantyFee;
    }

}
