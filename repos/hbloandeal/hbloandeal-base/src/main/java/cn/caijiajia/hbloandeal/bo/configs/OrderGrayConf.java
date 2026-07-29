package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.Map;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:48 2018/3/15
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderGrayConf {

    /** 订单灰度封装 */
    private Map<String, OrderGrayScene> orderGay;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderGrayScene {

        /** 单期逾期还*/
        private Boolean exceedRepay;

        /** 单期到期还*/
        private Boolean expireRepay;

        /** 单期提前还*/
        private Boolean earlyRepay;

        /** 提前结清:总代还 */
        private Boolean allClear;

        /** 不包含逾期的订单结清*/
        private Boolean clearNotContainExceed;

        /** 只包含逾期的订单结清*/
        private Boolean clearOnlyContainExceed;

        /** 包含逾期的订单结清*/
        private Boolean clearContainExceed;

        /** 只包含最后一期的提前结清*/
        private Boolean clearEarlyOnlyLastPlan;

        /** 只包含最后一期的到期结清*/
        private Boolean clearExpireOnlyLastPlan;

        /** 只包含最后一期的逾期结清*/
        private Boolean clearExceedOnlyLastPlan;

        /** 不包含逾期的多期还款*/
        private Boolean multiRepayNotContainExceed;

        /** 只包含逾期的多期还款*/
        private Boolean multiRepayOnlyExceed;

        /** 包含逾期的多期还款*/
        private Boolean multiRepayContainExceed;

        /** 提前单期还款提前天数限制*/
        private Integer earlyRepayLimitDays;
    }
}
