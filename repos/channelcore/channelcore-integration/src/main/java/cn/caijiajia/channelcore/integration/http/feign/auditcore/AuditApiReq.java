package cn.caijiajia.channelcore.integration.http.feign.auditcore;

import com.alibaba.fastjson.JSONObject;
import lombok.*;
/**
 * http://wiki.caijj.net/pages/viewpage.action?pageId=164579280
 * @author shaowei.duan
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuditApiReq {
	/** 用户id **/
	private String uid;
	@Builder.Default
	private String bizType="API_ADMIT_APPLY_AUDIT";
	/** 请求流水号 **/
	private String bizSerial;
	/** 业务场景（准入：admit OR 授信：apply） **/
	@Builder.Default
	private String scene = InputScene.admit.name();
	/** 渠道 **/
	private String channel;
	/** 手机号 **/
	private String mobile; //后续掩码处理
	/** 身份证 **/
	private String identificationNo;//后续掩码处理
	/** 撞库时间 **/
	private Long auditTime;
	@Builder.Default
	private JSONObject facts = new JSONObject();
	
    public enum InputScene {
    	admit , apply
    	;
    }
}
