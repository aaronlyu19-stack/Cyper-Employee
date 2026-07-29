package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloRepayPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563516L;
    /**
     * 放款结果
     **/
    private Integer result;

    /**
     * 还款计划表
     **/
    private List<HelloPlanResponse> repayPlan;


}
