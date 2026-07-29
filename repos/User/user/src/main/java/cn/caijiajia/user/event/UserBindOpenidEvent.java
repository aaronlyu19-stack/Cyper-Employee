package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 用户绑定openid事件
 */
@Getter
@Setter
@ToString
public class UserBindOpenidEvent extends ApplicationEvent {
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
	 * 绑定时间
	 */
	private Date bindAt;
	/**
	 * 业务流水号
	 */
	private String bizSerialNo;

	/**
	 * 构造方法
	 * @param source source
	 */
	public UserBindOpenidEvent(Object source) {
		super(source);
	}
}
