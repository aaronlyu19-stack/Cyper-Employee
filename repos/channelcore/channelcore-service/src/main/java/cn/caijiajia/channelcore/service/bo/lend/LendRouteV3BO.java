package cn.caijiajia.channelcore.service.bo.lend;

import cn.caijiajia.channelcore.enums.Indicator;
import lombok.*;

/**
 * 借款路由BO
 *
 * @author liuchenglong
 * @date 2025-07-23 14:36
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LendRouteV3BO {

    /**
     * 借款路由流水号
     */
    private String routeBizSerial;

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 是否使用权益
     */
    private Indicator chooseEquityLend;

    /**
     * 组装LendRouteV3BO
     *
     * @param uid              用户ID
     * @param channel          渠道
     * @param lendAmount       借款金额
     * @param stage            期数
     * @param couponId         优惠券ID
     * @param chooseEquityLend
     * @return LendRouteV3BO
     */
    public static LendRouteV3BO assembleLendRouteV3BO(String uid, String channel, Integer lendAmount, Integer stage, String couponId, Indicator chooseEquityLend) {
        return LendRouteV3BO.builder()
                .uid(uid)
                .channel(channel)
                .lendAmount(lendAmount)
                .stage(stage)
                .couponId(couponId)
                .chooseEquityLend(chooseEquityLend)
                .build();
    }
}
