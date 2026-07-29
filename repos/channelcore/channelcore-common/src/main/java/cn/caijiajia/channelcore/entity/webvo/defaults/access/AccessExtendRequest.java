package cn.caijiajia.channelcore.entity.webvo.defaults.access;

import cn.caijiajia.channelcore.enums.AccessWayEnum;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class AccessExtendRequest extends AccessRequest {
	private static final long serialVersionUID = 6556227291106643030L;
	/** 渠道 **//*
	private String channel;
	@NotBlank(message = "MD5不能为空")
    private String md5;
    private String productId;
    @NotBlank(message = "用户id不能为空")
    private String userId;*/
	/** md5类型 **/
	private Md5TypeEnum md5Type;
    /** 姓名 **/
    private String name;
    /** 手机号 **/
    private String mobile;
    /** 手机号md5 **/
	@FlowNodeBizData(type = ContextBizDataType.NO)
    private String mobileMd5;
    /** 身份证md5 **/
    private String idNoMd5;
    /** 身份证号 **/
    private String idNo;
	/**
	 * 撞库方式
	 * OFFLINE
	 * ONLINE
	 */
	private String accessWay = AccessWayEnum.ONLINE.name();

    public AccessExtendRequest() {
    	super();
    }
    
	@Builder(builderMethodName="accessV1RequestBuilder")
	public AccessExtendRequest(String channel, String md5, Md5TypeEnum md5Type, String productId,
							   String userId, String name, String mobile, String mobileMd5, String idNoMd5,
							   String idNo) {
		super(channel,md5,productId,userId,"{}",new JSONObject());
		this.md5Type = md5Type;
		this.name = name;
		this.mobile = mobile;
		this.mobileMd5 = mobileMd5;
		this.idNoMd5 = idNoMd5;
		this.idNo = idNo;
	}
    
}
