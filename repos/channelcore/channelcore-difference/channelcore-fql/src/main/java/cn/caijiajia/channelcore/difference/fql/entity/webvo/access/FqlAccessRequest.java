package cn.caijiajia.channelcore.difference.fql.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 撞库请求
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -5928419345185159904L;
    /**
     * 手机号MD5
     */
    @NotBlank(message = "手机号MD5不能为空")
    private String mobileHash;

    /**
     * 身份证号MD5
     */
    @NotBlank(message = "身份证号MD5不能为空")
    private String creditIdHash;

    /**
     * 姓名MD5
     */
    @NotBlank(message = "姓名MD5不能为空")
    private String nameHash;

}
