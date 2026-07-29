package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 14:09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendTrialRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 6856087760375919424L;

    private String openId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;

    /**
     * 借款金额
     * 单位：分
     */
    @NotNull(message = "‘借款金额’必填")
    private Integer amount;

    /**
     * 借款期数
     */
    @NotNull(message = "‘借款期数’必填")
    private Integer term;

}
