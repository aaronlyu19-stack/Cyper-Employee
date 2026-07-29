package cn.caijiajia.channelcore.difference.liantong.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class LiantongAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1121212333110101L;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String certNo;

    @NotBlank(message = "手机号不能为空")
    private String mobile;

    //预授信类型：0 正常预授信 1 补充预授信
    private String type;


}
