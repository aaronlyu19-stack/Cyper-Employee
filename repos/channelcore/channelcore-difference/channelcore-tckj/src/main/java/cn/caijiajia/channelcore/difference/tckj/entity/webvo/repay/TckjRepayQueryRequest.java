package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 15:50
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjRepayQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -1864166252025292415L;

    private String openId;

    /**
     * 订单编号
     * 一次授信申请多次提现时必填
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;

    /**
     * 还款订单id
     * 还款幂等id
     */
    @NotNull(message = "‘还款订单id’必填")
    private Long repayNo;

    /**
     * 还款期数
     * 期数：1,2,3...-1。-1表示所有期。
     * 只能是以上枚举值中的一种，不会出现1,2的情况。例如第一期，回传1。第二期，回传2。
     */
    @NotNull(message = "‘还款期数’必填")
    private Integer term;

}
