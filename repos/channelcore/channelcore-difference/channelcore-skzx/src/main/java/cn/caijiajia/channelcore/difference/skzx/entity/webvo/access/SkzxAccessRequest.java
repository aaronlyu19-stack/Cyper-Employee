package cn.caijiajia.channelcore.difference.skzx.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 360数科智信撞库请求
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
public class SkzxAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6266763239210478537L;
    /**
     * md5值
     */
    @NotBlank(message = "产品ID不能为空")
    private String md5;
    /**
     * md5模式
     * I_M: 同时传身份证 MD5 和手机号 MD5,中间用下划线分隔
     */
    @NotBlank(message = "用户姓名不能为空")
    private String mode;

}
