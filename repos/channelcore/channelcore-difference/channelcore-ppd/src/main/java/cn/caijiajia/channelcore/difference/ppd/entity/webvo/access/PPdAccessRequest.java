package cn.caijiajia.channelcore.difference.ppd.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description AccessRequest
 * @date 2020/7/14 3:37 下午
 */
@Data
public class PPdAccessRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 11111112222223333L;
    @NotBlank(message = "MD5不能为空")
    private String md5;
//    @NotBlank(message = "产品编号不能为空")
    private String productId;


}
