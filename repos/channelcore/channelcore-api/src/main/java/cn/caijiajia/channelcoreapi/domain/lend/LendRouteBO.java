package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款路由
 *
 * @author liuchenglong
 * @date 2025-02-18 19:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendRouteBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 优惠券id
     */
    private String couponId;

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum businessType;

    /**
     * 借款产品
     */
    private String productCode;

    private String lendSource;

    /**
     * 是否走权益
     */
    private Indicator chooseRight = Indicator.N;



}
