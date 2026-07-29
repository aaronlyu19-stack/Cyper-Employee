package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/15.
 * 不支持还款文案话术
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotSupportRepayMsg {

    /**
     * 不支持结清话术
     */
    private String clearMsg;

    /**
     * 单期提前不支持话术
     */
    private String singleEarlyMsg;

    /**
     * 已还分期对资未结清的话术
     */
    private String precedePlanNotAllPayOffMsg;

}
