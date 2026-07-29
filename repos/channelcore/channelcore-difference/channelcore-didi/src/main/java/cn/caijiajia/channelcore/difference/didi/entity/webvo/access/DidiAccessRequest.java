package cn.caijiajia.channelcore.difference.didi.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class DidiAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 2121212333110101L;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String idNo;

    @NotBlank(message = "手机号不能为空")
    private String mobile;

    @NotBlank(message = "身份证号/手机号编码类型不能为空")
    private String encodeType;



}
