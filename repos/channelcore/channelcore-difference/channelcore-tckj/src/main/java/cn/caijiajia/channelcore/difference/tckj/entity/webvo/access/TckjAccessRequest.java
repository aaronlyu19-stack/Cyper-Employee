package cn.caijiajia.channelcore.difference.tckj.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 58同城撞库请求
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
public class TckjAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6266763239210478537L;
    /**
     * 产品ID
     */
    @NotBlank(message = "产品ID不能为空")
    private String productId;
    /**
     * 用户姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 用户加密信息（身份证等）
     * MD5(身份证)_MD5(手机号)
     */
    @NotBlank(message = "用户加密信息不能为空")
    private String phoneIdCard;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
