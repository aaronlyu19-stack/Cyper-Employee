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
public class HelloRepaySubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563328L;
    /**
     * 还款受理结果0:受理成功1:受理失败
     **/
    private Integer result;

    /**
     * 合作方扣款编号（合作方）
     **/
    private String thirdCode;

    /**
     * 失败原因(申请失败时返回)
     **/
    private String errMsg;


}
