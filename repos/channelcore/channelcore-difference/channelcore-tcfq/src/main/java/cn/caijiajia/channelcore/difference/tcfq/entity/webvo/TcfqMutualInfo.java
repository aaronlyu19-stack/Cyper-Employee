package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * @description: 交互信息
 * @author: xiajiyun
 * @createDate: 2022-11-30 2:06 下午
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqMutualInfo extends RestFulRequestBody {

    private static final long serialVersionUID = 5559717142632982437L;

    /**
     * 申请授信时间
     */
    @NotNull(message = "申请授信时间")
    private Long applyCreditTime;

    /**
     * 各环节资料填写时长
     */
    @NotNull(message = "各环节资料填写时长")
    private Integer informationDuration;

    /**
     * 申请交易时间
     */
    @NotNull(message = "申请交易时间")
    private Long applyTradeTime;
}
