package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 3848716546010995914L;
    /**
     * 用户ID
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
     * 分期乐订单id
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "分期乐订单id必填")
    private String fqlOrderId;

    /**
     * 合作方借钱订单号
     * 异常情况可能会不传
     */
    private String partnerOrderId;

}
