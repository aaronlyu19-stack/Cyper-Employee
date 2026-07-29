package cn.caijiajia.channelcore.difference.bairong.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class BairongAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1121212333131332L;

    //"身份证MD5"
    @NotBlank(message = "身份证MD5不能为空")
    private String cidMD5;

    //手机号MD5
    @NotBlank(message = "手机号MD5不能为空")
    private String phoneMD5;

}
