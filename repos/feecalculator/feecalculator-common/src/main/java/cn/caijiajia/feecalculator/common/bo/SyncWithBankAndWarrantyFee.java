package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SyncWithBankAndWarrantyFee extends EqualPrincipalAndEqualFee {

    private CouponFixedFeeRateResult couponFixedFeeRateResult;

    @Deprecated
    private BankStageOrderBo bankStageOrder;

    private BankStageOrderBo bankStageOrderBo;
}
