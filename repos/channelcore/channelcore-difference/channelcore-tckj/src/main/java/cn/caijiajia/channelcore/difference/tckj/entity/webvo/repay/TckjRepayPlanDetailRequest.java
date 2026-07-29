package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 13:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepayPlanDetailRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4083811654878499963L;
    private String openId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;

    /**
     * 还款期数
     * 期数：1,2,3...-1。-1表示所有期。
     * 只能是以上枚举值中的一种，不会出现1,2的情况。例如第一期，回传1。第二期，回传2。
     */
    @NotBlank(message = "‘还款期数’必填")
    private String term;
}
