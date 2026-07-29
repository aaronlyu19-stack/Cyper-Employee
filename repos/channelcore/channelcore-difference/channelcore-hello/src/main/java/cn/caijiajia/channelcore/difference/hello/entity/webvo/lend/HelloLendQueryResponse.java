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
public class HelloLendQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563612L;
    /**
     * 放款结果0:放款成功1:放款失败2:放款中3:无申请记录
     **/
    private Integer result;

    /**
     * 失败原因放款失败时返回
     **/
    private String errMsg;

    /**
     * 放款卡号放款成功时返回
     **/
    private String payCard;

    /**
     * 放款金额放款成功时返回
     **/
    private Integer payAmount;


    /**
     * 放款时间放款成功时返回
     **/
    private String payDate;

    /**
     * 渠道放款编号(成功时返回）
     **/
    private String loanId;


}
