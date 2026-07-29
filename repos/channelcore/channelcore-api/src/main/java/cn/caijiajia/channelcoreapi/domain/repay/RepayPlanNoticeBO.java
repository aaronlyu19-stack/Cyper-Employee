package cn.caijiajia.channelcoreapi.domain.repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款计划通知对象
 *
 * @author liuchenglong
 * @date 2025-03-07 17:54
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayPlanNoticeBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户 id
     */
    private String cuid;

    /**
     * 用户 id
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借款流水号
     */
    private String lendSerial;

}
