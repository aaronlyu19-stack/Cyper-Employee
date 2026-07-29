package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 绑卡签约请求
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlSignCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 5974227103688686326L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 合作方授信流水号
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
    @NotBlank(message = "绑定银行卡号不能为空")
    private String cardNo;

    /**
     * 绑卡人在银行预留手机号
     */
    private String mobile;

    /**
     * 用户收到的短信验证码
     */
    @NotBlank(message = "短信验证码不能为空")
    private String validCode;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String token;


}
