package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.access;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class ZhonganAccessRequest extends ZhonganRequestBody {

    private static final long serialVersionUID = 3121212333110101L;

    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String certiNo;

    @NotBlank(message = "手机号不能为空")
    private String phone;




}
