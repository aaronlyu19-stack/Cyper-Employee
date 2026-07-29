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
public class HelloRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563514L;

    /**
     * 还款结果0:还款成功1:还款失败2:处理中3:无申请记录
     **/
    private Integer result;

    /**
     * 还款成功时间
     **/
    private String repayTime;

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

    /**
     * 失败原因还款失败时必填
     **/
    private String errMsg;

    /**
     * 第三方订单号
     **/
    private String thirdCode;

}
