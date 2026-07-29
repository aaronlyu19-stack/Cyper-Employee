package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import lombok.*;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SyncWithBank extends BaseLendingTrial {
    @NotNull
    private String uid;
    @NotNull
    private String bank;
    @NotNull
    private String assetId;
    @NotNull
    private BusinessTypeEnum businessType;

    private BankStageOrderBo bankStageOrderBo;

    @Size(min = 1, max = 1)
    private Map<RateType, BigDecimal> rate;

}
