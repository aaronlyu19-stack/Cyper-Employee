package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 15:42
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -6095198259097597576L;
    /**
     * 用户 ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;

    /**
     * 合作方授信流水号
     * 授信接口返回的合作方授信流水号
     */
    private String creditFlowId;

    /**
     * 借款金额
     */
    @NotNull(message = "借款金额必填")
    @Min(value = 500 , message = "借款金额必须大于 500元")
    private Double amount;

    /**
     * 还款方式
     */
    @NotNull(message = "还款方式必填")
    private Integer repayType;


    /**
     * 优惠券id
     */
    private String discountId;

}
