package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloRepayQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563515L;
    /**
     * 哈啰用户唯一标识
     **/
    @NotBlank(message = "‘哈啰用户唯一标识不能为空")
    private String openId;

    /**
     * 还款申请编号
     **/
    @NotBlank(message = "‘还款申请编号不能为空")
    private String repayApplyId;

}
