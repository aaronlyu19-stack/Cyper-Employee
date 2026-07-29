package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 1绑卡列表请求
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -1023037906851313633L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 授信流水号
     */
    private String creditFlowId;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String creditId;

    /**
     * 绑卡人姓名
     */
    @NotBlank(message = "绑卡人姓名不能为空")
    private String name;

    /**
     * 绑定银行卡
     */
    @NotBlank(message = "绑定银行卡不能为空")
    private String cardNo;

    /**
     * 绑卡人在银行预留手机号
     */
    @NotBlank(message = "银行预留手机号不能为空")
    private String mobile;

    /**
     * 银行编码, 已经约定需要传过来，为空会拿不到银行卡名称
     */
    @NotBlank(message = "银行编码不能为空")
    private String bankCode;


}
