package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

/**
 * 用户修改手机号事件
 */
@Getter
@Setter
@ToString
public class ChangeMobileEvent extends ApplicationEvent {

	private String uid;
	private String oldMobile;
	private String newMobile;
	private String newMobileOldUid;
	private String newMobileOldStatus;
	private String newMobileNewStatus;
	private String scene;
	private String bizSerialNo;

	public ChangeMobileEvent(Object source) {
		super(source);
	}
}
