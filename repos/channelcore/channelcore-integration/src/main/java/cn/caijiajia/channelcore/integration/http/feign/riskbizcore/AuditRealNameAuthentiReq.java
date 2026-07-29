package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuditRealNameAuthentiReq {
	/** 姓名 **/
	private String name;
	/** 手机号 **/
	private String mobile;
	/** 身份证号 **/
	private String idNo;
	/** 身份证-正面 **/
	private ImageInfoReq idFront;
	/** 身份证-背面 **/
	private ImageInfoReq idBack;
	/** 活体-大头照 **/
	private ImageInfoReq liveNess;
	/** 流水号 **/
	private String bizSerialNo;
	/** 身份证手机号合并md5 **/
	private String uid;
	/** 渠道 **/
	private String channel;
}
