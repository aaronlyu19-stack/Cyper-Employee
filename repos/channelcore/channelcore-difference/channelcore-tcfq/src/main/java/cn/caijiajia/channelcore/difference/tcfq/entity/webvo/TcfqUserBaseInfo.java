package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 用户基本信息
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
public class TcfqUserBaseInfo extends RestFulRequestBody {
    private static final long serialVersionUID = 200609975184291053L;

    /**
     * 注册手机号
     */
    @NotBlank(message = "注册手机号不能为空")
    private String mobile;
    /**
     * 学历
     */
    @NotBlank(message = "学历不能为空")
    private String educationEnum;
    /**
     * 婚姻
     */
    @NotBlank(message = "婚姻不能为空")
    private String marriageEnum;
    /**
     * 职业
     */
    @NotBlank(message = "职业不能为空")
    private String occupationEnum;
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    private String companyName;
    /**
     * 邮箱
     */
    private String email;
}
