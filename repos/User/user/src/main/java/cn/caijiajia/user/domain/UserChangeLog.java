package cn.caijiajia.user.domain;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 用户信息变更流水表
 */
@Entity(name = "user_change_log")
@Data
public class UserChangeLog {
	/**
	 * 自增主键
	 */
	@Id
	@Column(name = "id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	/**
	 * 用户id
	 */
	@Column(name = "uid")
	private String uid;
	/**
	 * 变更日志id
	 */
	@Column(name = "change_log_id")
	private String changeLogId;
	/**
	 * 业务流水id
	 */
	@Column(name = "biz_serial_no")
	private String bizSerialNo;
	/**
	 * 用户事件
	 */
	@Column(name = "user_event")
	private String userEvent;
	/**
	 * 属性类型(status:状态、mobile:手机号)
	 */
	@Column(name = "attr_type")
	private String attrType;
	/**
	 * 旧值
	 */
	@Column(name = "old_value")
	private String oldValue;
	/**
	 * 新值
	 */
	@Column(name = "new_value")
	private String newValue;
	/**
	 * 创建时间
	 */
	@Column(name = "created_at")
	private Date createdAt;
	/**
	 * 更新时间
	 */
	@Column(name = "updated_at")
	private Date updatedAt;
}
