package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

/**
 * 用户注册事件
 */
@Getter
@Setter
@ToString
public class RegisterEvent extends ApplicationEvent {

	private String uid;
	private String mobile;
	private String bizSerialNo;
	private String channel;

	public RegisterEvent(Object source) {
		super(source);
	}
}
