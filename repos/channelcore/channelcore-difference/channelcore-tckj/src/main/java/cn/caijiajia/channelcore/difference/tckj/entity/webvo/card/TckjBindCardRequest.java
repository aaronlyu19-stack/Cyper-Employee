package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 58同城绑卡列表请求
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
public class TckjBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -188632389110176501L;
    /**
     * 订单编号
     */
    @NotNull(message = "订单编号不能为空")
    private Long orderId;
    /**
     * 绑卡流水号
     */
    @NotNull(message = "绑卡id不能为空")
    private Long bindNo;
    /**
     * 绑卡卡号
     */
    @NotBlank(message = "绑卡卡号不能为空")
    private String bankCard;
    /**
     * 绑卡开户行
     */
    @NotBlank(message = "绑卡开户行不能为空")
    private String openBank;
    /**
     * 姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
    /**
     * 银行预留手机号
     */
    @NotBlank(message = "银行预留手机号不能为空")
    private String phone;
    /**
     * 绑卡的卡类型
     */
    @NotNull(message = "绑卡的卡类型不能为空")
    private Integer cardType;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
