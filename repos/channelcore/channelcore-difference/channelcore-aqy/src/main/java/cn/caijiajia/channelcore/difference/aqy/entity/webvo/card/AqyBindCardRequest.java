package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 1绑卡列表请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4173656232080268429L;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String bindNo;

    /**
     * 绑卡卡号
     */
    @NotBlank(message = "绑卡卡号不能为空")
    private String cardNo;

    /**
     * 绑卡的卡类型
     */
    private String cardType;

    /**
     * 绑卡开户行
     */
    private String bankNo;

    /**
     * 姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idNo;

    /**
     * 银行预留手机号
     */
    @NotBlank(message = "银行预留手机号不能为空")
    private String mobile;

}
