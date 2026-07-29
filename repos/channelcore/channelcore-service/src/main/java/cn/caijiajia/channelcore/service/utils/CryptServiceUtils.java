package cn.caijiajia.channelcore.service.utils;

import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
/**
 * <strong>加解密服务</strong>
 * @author shaowei.duan
 */
public interface CryptServiceUtils {
	/**
	 * <strong>加密</strong>
	 * @param response
	 */
	Response encrypt (Response response) ;
	
	/**
	 * <strong>解密</strong>
	 * @param request
	 */
	Request decrypt (Request request) ;
	
	/**
	 * <strong>通知对象加密</strong>
	 * @param partner
	 * @param request
	 * @return
	 */
	Request notificationEncrypt (String partner , Request request);

	/**
	 * <strong>通知对象解密</strong>
	 * @param partner
	 * @param responseString
	 * @return
	 */
	String notificationDecrypt (String partner , String responseString);
	
	/**
	 * <strong>设置加解密服务归属</strong>
	 * </br>
	 *  * 目前接入方式只有 “数禾标准”、“非数禾标准” 
	 *  </br>
	 *  *  “数禾标准” 此值设置为 “default_Groupling”默认组 , “非数禾标准”值设置为 “渠道”即可
	 * @return {@value 请见application.properties#system.groupling属性}
	 */
	String setGrouplingValue () ;
}
