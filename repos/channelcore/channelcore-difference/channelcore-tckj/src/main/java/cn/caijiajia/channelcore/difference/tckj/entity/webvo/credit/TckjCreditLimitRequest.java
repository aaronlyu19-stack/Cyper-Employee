package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 58同城查询授信额度请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjCreditLimitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4933417513029408074L;
    /**
     * 订单编号
     */
    @NotNull(message = "订单编号不能为空")
    private Long orderId;
    /**
     * 用户姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 身份证
     */
    @NotBlank(message = "身份证不能为空")
    private String idCard;
    /**
     * 用户手机号码
     */
    @NotBlank(message = "用户手机号码不能为空")
    private String phone;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
