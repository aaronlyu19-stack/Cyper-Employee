package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 用户解除绑定openid事件
 */
@Getter
@Setter
@ToString
public class UserUnBindOpenidEvent extends ApplicationEvent {
	private static final long serialVersionUID = 1L;
	/**
	 * uid
	 */
	private String uid;
	/**
	 * openId
	 */
	private String openId;
	/**
	 * 解绑时间
	 */
	private Date unBindAt;
	/**
	 * 业务流水号
	 */
	private String bizSerialNo;
	/**
	 * 构造方法
	 * @param source source
	 */
	public UserUnBindOpenidEvent(Object source) {
		super(source);
	}
}
