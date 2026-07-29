package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 还款试算
 *
 * @author: wuqingwu
 * @create: 2025/02/10 17:08
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayTrialApplyBO {

    /**
     * 还款试算请求流水号
     */
    private String channelRepayTrialSerial;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 数禾订单号
     */
    private String orderNo;
    /**
     * 还款期数
     */
    private List<Integer> stages;

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;
}
