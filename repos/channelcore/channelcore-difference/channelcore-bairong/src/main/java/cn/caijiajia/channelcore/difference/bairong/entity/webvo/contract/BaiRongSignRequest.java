package cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class BaiRongSignRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1121212333122218L;

    private String applyId;

    /**
     * 1-进件申请; 2-确认借款; 3-绑卡; 4-放款后查看已签署协议
     * */
    @NotBlank(message = "页面类型不能为空")
    private String optType;

    private Double loanAmount;

    private Integer loanPeriod;

    private String loanReason;

}
