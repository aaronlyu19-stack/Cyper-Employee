package cn.caijiajia.channelcore.difference.hello.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloLendTrialPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563523L;

    /**
     * 当前期次
     **/
    private Integer period;

    /**
     * 本金单位:分
     **/
    private Integer principal;

    /**
     * 费用单位:分
     **/
    private Integer fee;

    /**
     * 利息单位:分
     **/
    private Integer interest;


    /**
     * 还款日
     **/
    private String repayDate;


}
