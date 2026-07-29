package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 甜橙分期撞库请求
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
public class TcfqAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6266763239210478537L;
    /**
     * 用户姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 身份证号md5大写
     */
    @NotBlank(message = "身份证号md5")
    private String idNo;
    /**
     * 手机号码的MD5大写
     */
    @NotBlank(message = "手机号码md5")
    private String mobileNo;
    /**
     * 合作方用户ID
     */
    private String userId;

}
