package cn.caijiajia.channelcore.difference.hello.entity.webvo.lend;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloLendTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563522L;
    /**
     * 哈啰用户唯一标识
     **/
    @NotBlank(message = "‘哈啰用户唯一标识不能为空")
    private String openId;

    /**
     * 授信申请
     **/
    @NotBlank(message = "‘授信申请不能为空")
    private String creditApplyId;
    /**
     *借款金额（单位:分）
     **/
    @NotNull(message = "‘借款金额不能为空")
    private Integer amount;
    /**
     *总期次
     **/
    @NotNull(message = "‘总期次不能为空")
    private Integer totalPeriod;
    /**
     * 计息方式1:等本等费2:等额本息
     **/
    @NotBlank(message = "‘计息方式不能为空")
    private String repayType;
    /**
     * 合作方产品编号
     **/
    private String productId;


}
