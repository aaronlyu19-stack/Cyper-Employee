package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563326L;

    /**
     * 放款结果0:成功1:未放款2:已结清(当前已还)3:试算失败
     **/
    private Integer result;

    /**
     * 应还金额单位:分
     **/
    private Integer amount;

    /**
     * 应还本金单位:分
     **/
    private Integer principal;

    /**
     * 应还利息单位:分
     **/
    private Integer interest;

    /**
     * 应还费用单位:分
     **/
    private Integer fee;

    /**
     * 应还罚息单位:分
     **/
    private Integer overdue;

    /**
     * 提前还款手续费单位:分
     **/
    private Integer lateFee;


}
