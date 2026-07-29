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
public class HelloRepayTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563327L;
    /**
     * 哈啰用户唯一标识
     **/
    @NotBlank(message = "‘哈啰用户唯一标识不能为空")
    private String openId;

    /**
     * 借款申请编号
     **/
    @NotBlank(message = "‘借款申请编号不能为空")
    private String loanApplyId;

    /**
     * 还款类型1:当期结清2:逾期还款3:全部结清
     **/
    @NotBlank(message = "‘还款类型不能为空")
    private String repayType;

    /**
     * 还款期次多期以逗号隔开
     **/
    private String periods;

}
