package cn.caijiajia.channelcore.entity.webvo.defaults.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import javax.validation.constraints.NotBlank;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccessRequest  extends RestFulRequestBody {
	private static final long serialVersionUID = -7090582133874243873L;
	/** 渠道 **/
	private String channel;
    /** md5参数必填 **/
	@NotBlank(message = "MD5不能为空")
    private String md5;
	/** 渠道产品id **/
    private String productId;
    /** 渠道用户id **/
    @NotBlank(message = "用户id不能为空")
    private String userId;
    /** 渠道扩展字段 **/
    @Deprecated
    private String extInfo;//扩展信息
    //扩展对象
    @Builder.Default
    private JSONObject extJsonObject = new JSONObject();

}
