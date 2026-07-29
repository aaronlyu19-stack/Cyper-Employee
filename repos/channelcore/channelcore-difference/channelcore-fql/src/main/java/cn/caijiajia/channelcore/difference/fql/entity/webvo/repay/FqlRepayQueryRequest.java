package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlRepayQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 5193313777427177748L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;

    /**
     * 分期乐还款单号
     */
    @NotBlank(message = "分期乐还款单号必填")
    private String fqlTransId;

    /**
     * 合作方还款单号
     */
    @NotBlank(message = "合作方还款单号必填")
    private String partnerTransId;

}
