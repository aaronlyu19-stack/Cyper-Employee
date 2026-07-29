package cn.caijiajia.feecalculator.common.v2.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2020/5/12 21:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalcTrialPlanBo {

    private int principal;

    private int stage;

    private BigDecimal annualFeeRate;

    private Date lendDate;

    private AccountConfig accountConfig;

    private String adjustmentRules;

}
