package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepayResultNotify extends RestFulRequestBody {
    private static final long serialVersionUID = 9208382272709088131L;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private Long orderId;

    /**
     * 还款订单id
     * 还款幂等id
     */
    private Long repayNo;

    /**
     * 还款结果
     * 0：还款成功，1：还款失败，2：处理中，
     */
    private Integer result;

    /**
     * 还款期数
     * 期数：1,2,3...-1。-1表示所有期。
     * 只能是以上枚举值中的一种，不会出现1,2的情况。例如第一期，回传1。第二期，回传2。
     */
    private Integer term;

    /**
     * 还款完成时间
     * 单位：毫秒；长度：13。时间戳
     */
    private Long finishTime;

    /**
     * 还款类型
     * 1：正常还款、2：提前结清
     */
    private Integer repayType;

    /**
     * 还款失败原因
     */
    private String reason;

    /**
     * 失败类型
     */
    private Integer failType;
}
