package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 用户注销事件
 */
@Getter
@Setter
@ToString
public class CloseEvent extends ApplicationEvent {

	private String uid;
	private String mobile;
	private String bizSerialNo;
	private String oldStatus;
	private Date closeAt;

	public CloseEvent(Object source) {
		super(source);
	}
}
