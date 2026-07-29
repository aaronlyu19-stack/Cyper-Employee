package cn.caijiajia.channelcore.service.bo.account;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * <strong>用户交易业务类型</strong>
 * 
 * @author shaowei.duan
 *
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserTradBusineTypeInBo extends AbstractSerializable{
	private static final long serialVersionUID = -6398443264210464362L;
	/** 还呗用户ID **/
	private String uid ;
	/** API渠道 **/
	private String channel ;
	/**
	 * 授信进件渠道流水号
	 */
	private String serial;
}
