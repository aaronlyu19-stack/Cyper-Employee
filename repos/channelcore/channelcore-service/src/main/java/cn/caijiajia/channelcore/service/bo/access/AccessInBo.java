package cn.caijiajia.channelcore.service.bo.access;

import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.AccessWayEnum;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccessInBo extends AbstractSerializable {
	private static final long serialVersionUID = 6855140219479175667L;
	/** 渠道 **/
	private String channel ;
	/** 内部流水号 **/
	private String bizSerialNo;
	private String productId ;
	/** 渠道md5值 **/
	private String md5 ;
	/** 渠道md5类型（默认：身份证md5） **/
	@Builder.Default
	private Md5TypeEnum md5Type = Md5TypeEnum.MD5_TYPE_CERTIFICATENO;
	/** 准入步骤 （准入-撞库|进件-撞库） **/
	@Builder.Default
	private AccessStepEnum accessStep = AccessStepEnum.ACCESS;
	/** 用户ID **/
    private String userId;
    /** 姓名 **/
    private String name;
    /** 手机号 **/
    private String mobile;
    /** 手机号md5 **/
    private String mobileMd5;
    /** 身份证md5 **/
    private String idNoMd5;
    /** 身份证号 **/
    private String idNo;
    private String uid;
    /** 扩展字段 **/
    @Builder.Default
    private JSONObject extInfo = new JSONObject();
    /** 执行完成后赋值 **/
    private String accessExtinfo;
    /** 撞库策略 **/
    private AccessStrategyOutBo accessStrategyOutBo;

	/**
	 * 撞库方式
	 */
	private String accessWay = AccessWayEnum.ONLINE.name();

    /**
     * 撞库表#extinfo扩展字段类
     * 
     * @author shaowei.duan
     */
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class PersistentAccessExtInfoJSON {
    	/** 耗时毫秒 etunnel接口 **/
    	@Builder.Default
    	private long costEtunn = 0L;
    	/** 耗时毫秒 风控接口 **/
    	@Builder.Default
    	private long costRisk = 0L;
    	/** 耗时毫秒 轻资产接口 **/
    	@Builder.Default
    	private long costLight = 0L;
    	/** 手机号md5 **/
    	private String mobileMd5;
    	private String uid;
    	/** 身份证md5 **/
    	private String idNoMd5;
    	/** 用户ID **/
    	private String userId;
        /** 姓名 **/
        private String name;
    	/** 调用风控接口入参 **/
    	private AuditApiReq inputdata;
    	/** 调用风控接口提取风控参数 **/
    	@Builder.Default
    	private JSONObject outputdata = new JSONObject();


		/** 耗时毫秒 风险输入项 **/
		@Builder.Default
		private long costRedis = 0L;
		/** 耗时毫秒 实名信息 **/
		@Builder.Default
		private long costPersonas = 0L;
		/** 耗时毫秒 扩展信息 **/
		@Builder.Default
		private long costExtend = 0L;
    	
    }
}
