package cn.caijiajia.channelcore.difference.zhx.entity.mqdto;

import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ZhxNotifOutDto implements Response {

	/** 响应码 **/
	@Builder.Default
	private String code = RespChannelCoreCode.SUCCESS.getCode();
	/** 响应消息 **/
	@Builder.Default
	private String msg = RespChannelCoreCode.SUCCESS.getMsg();
	/** 请求流水号 **/
	private String responseNo ;
	/** 业务响应时间,时间格式：时间戳 **/
	private String responseTime ;
	/** 渠道号 **/
	private String partner;
	/** 业务数据 **/
	private String bizContent ;
	
	private String routeNameOrig;
	
	/** 签名 **/
	/*private String sign ;*/
	/** 网络耗时 **/
	private String cosNet;
	/** 总耗时 **/
	private String cosTotal;

	public boolean isSuccess() {
        return RespChannelCoreCode.SUCCESS.getCode().equals(this.code);
    }
	
    public static ZhxNotifOutDto
                  success(String bizContent, String responseNo) {
    	ZhxNotifOutDto result = new ZhxNotifOutDto();
        result.setCode(RespChannelCoreCode.SUCCESS.getCode());
        result.setMsg(RespChannelCoreCode.SUCCESS.getMsg());
        result.setBizContent(bizContent);
        result.setResponseTime(String.valueOf(System.currentTimeMillis()));
        result.setResponseNo(responseNo);
        return result;
    }
    
    public static ZhxNotifOutDto
                 success(String bizContent, String responseNo, String cosNet, String cosTotal) {
    	ZhxNotifOutDto result = ZhxNotifOutDto.success(bizContent, responseNo);
		result.setCosNet(cosNet);
		result.setCosTotal(cosTotal);
		return result;
	}
    
    public static ZhxNotifOutDto
                 fail(String code, String message, String responseNo) {
    	ZhxNotifOutDto result = new ZhxNotifOutDto();
        result.setCode(code);
        result.setMsg(message);
        result.setResponseTime(String.valueOf(System.currentTimeMillis()));
        result.setResponseNo(responseNo);
        return result;
    }
    
    public static ZhxNotifOutDto
			    fail(String code, String message, String responseNo, String cosNet, String cosTotal) {
    	ZhxNotifOutDto result = ZhxNotifOutDto.fail(code, message, responseNo);
		result.setCosNet(cosNet);
		result.setCosTotal(cosTotal);
		return result;
	}
    
}
