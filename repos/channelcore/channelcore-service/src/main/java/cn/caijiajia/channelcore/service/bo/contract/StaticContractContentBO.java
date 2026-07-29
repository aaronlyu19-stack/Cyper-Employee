package cn.caijiajia.channelcore.service.bo.contract;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <strong>静态协议对象</strong>
 *
 * @author shaowei.duan
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class StaticContractContentBO extends AbstractSerializable{
	private static final long serialVersionUID = -4921799638576225281L;
	/** 静态协议页面标题 **/
	private String pageTitle;
	/** 静态协议内容 **/
	private String contractText;
	/** 渠道用户ID **/
	private String userId;
	/** 渠道注册手机号(掩码) **/
	private String mobile;
	/** 页面模版 **/
	private String ftlPage;
}
