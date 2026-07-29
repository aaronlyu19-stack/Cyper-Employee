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
public class HelloLendSubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563525L;
    /**
     * 受理结果0:受理成功1:受理失败2:受理拒绝
     **/
    private Integer result;

    /**
     * 渠道放款编号(成功时返回）
     **/
    private String loanId;

    /**
     * 失败原因(申请失败时返回)
     **/
    private String errMsg;


}
