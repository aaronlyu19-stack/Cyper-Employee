package cn.caijiajia.channelcore.difference.hello.entity.webvo.access;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description AccessRequest
 * @date 2020/7/14 3:37 下午
 */
@Data
public class HelloAccessRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1902127617339021603L;

    @NotBlank(message = "用户id不能为空")
    private String openId;
//    @NotBlank(message = "产品id不能为空")
    private String idNo;
    @NotBlank(message = "手机号不能为空")
    private String mobileNo;

    private String custName;
//    @NotBlank(message = "产品编号不能为空")
    private String productId;



}
