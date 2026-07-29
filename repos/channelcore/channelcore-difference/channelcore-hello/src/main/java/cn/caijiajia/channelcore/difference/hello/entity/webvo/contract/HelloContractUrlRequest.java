package cn.caijiajia.channelcore.difference.hello.entity.webvo.contract;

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
public class HelloContractUrlRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1253948126009563618L;
    /**
     * 哈啰用户唯一标识
     **/
    @NotBlank(message = "‘哈啰用户唯一标识不能为空")
    private String openId;

    /**
     * 业务类型(1.授信2.放款；3.绑卡)
     **/
    @NotBlank(message = "‘业务类型不能为空")
    private String bizType;

    /**
     * 业务流水
     **/
    @NotBlank(message = "‘业务流水不能为空")
    private String applyId;
    /**
     * 借款金额单位:分
     **/
    private Integer amount;

    /**
     * 期数
     **/
    private Integer period;


}
