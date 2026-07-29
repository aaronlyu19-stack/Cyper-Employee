package cn.caijiajia.channelcore.difference.vivo.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VivoAccessRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1100000000121L;
    /** 身份证MD5 **/
    @NotBlank(message = "身份证MD5不能为空")
    private String idNo;
    /** 手机号MD5 **/
    @NotBlank(message = "手机号MD5不能为空")
    private String mobile;
    /** openId **/
    @NotBlank(message = "openId不能为空")
    private String openId;
    private String userId;
    private String productId;

}
