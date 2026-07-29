package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.List;

/**
 * @author LiLinZhi
 * @date 2017-12-26 上午9:56
 */
@Data
public class WeChatPayLimitConfig {

    /**
     * 未知状态订单过期置失败时长
     */
    private Integer unknownOrderExpiredHour = 48;

    /**
     * 订单创建后在保护期内不发起查询
     */
    private Integer orderQueryProtectedMinute = 30;

    private Integer orderQueryRangeHour = 24;

    private Integer orderQueryThreadNum = 10;

    private List<String> orderFailedCodes;
}
