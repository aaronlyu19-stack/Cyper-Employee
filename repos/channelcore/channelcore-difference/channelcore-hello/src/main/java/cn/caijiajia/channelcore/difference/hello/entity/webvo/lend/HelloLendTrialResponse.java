package cn.caijiajia.channelcore.difference.hello.entity.webvo.lend;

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
public class HelloLendTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563521L;
    /**
     * 授信年利率
     **/
    private String interestRate;

    /**
     * 利率类型，1日利率，2月利率，3年利率
     **/
    private Integer rateCode;

    /**
     * 总期数
     **/
    private Integer totalPeriod;


    /**
     * 还款计划表
     **/
    private List<HelloLendTrialPlanResponse> repayPlan;


}
