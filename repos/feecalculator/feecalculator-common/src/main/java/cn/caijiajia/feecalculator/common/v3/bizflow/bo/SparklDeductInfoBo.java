package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-05-29.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SparklDeductInfoBo {

    /**
     * 扣款单业务流水号
     */
    private String bizSerial;

    /**
     * 分期计划（包含优惠，提前结清，还款入账各成分变动）
     */
    private List<StagePlanInfoBo> repayPlanList;

}
