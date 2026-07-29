package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 该订单放款成功日x日内不得还款对客message
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayLimitConf {

    /**
     * 天数限制
     */
    private Integer limitDays;

    /**
     * 提示话术
     */
    private String message;

}