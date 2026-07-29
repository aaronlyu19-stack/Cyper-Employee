package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 埋点信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqTrackingInfo extends RestFulRequestBody {
    private static final long serialVersionUID = -1556441025822678688L;

    /**
     * 注册时间
     */
    @NotNull(message = "注册时间不能为空")
    private Long registerDate;
    /**
     * 首次登录时间
     */
    @NotNull(message = "首次登录时间不能为空")
    private Long firstLoginDate;
    /**
     * 日最高登录次数
     */
    private Integer dayaMaxLoginNum;
    /**
     * 周最高登录次数
     */
    private Integer weekMaxLoginNum;
    /**
     * 登录验证方式
     */
    @NotBlank(message = "登录验证方式不能为空")
    private String loginMode;
    /**
     * 修改手机号时间
     */
    private Long modifyPhoneNoTime;
    /**
     * 修改登录密码时间
     */
    private Long modifyLoginPwTime;
}
