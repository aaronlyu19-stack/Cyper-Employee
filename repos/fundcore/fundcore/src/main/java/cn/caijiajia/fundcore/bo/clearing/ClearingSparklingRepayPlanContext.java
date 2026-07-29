package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款成功上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingSparklingRepayPlanContext extends ClearingContext {

    /**
     * sparkling 还款计划
     */
    private SparklingRepayPlanDto repayPlanDto;

}
