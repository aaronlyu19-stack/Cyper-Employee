package cn.caijiajia.user.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Date;

/**
 * 第三方平台信息变更表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "third_party_platform_info_change_log")
public class ThirdPartyPlatformInfoChangeLog {

	/**
	 *自增主键
	 */
	@Id
	@Column(name = "id")
	private Long id;
	/**
	 *用户在这个应用的openid
	 */
	@Column(name = "open_id")
	private String openId;
	/**
	 *变更日志id
	 */
	@Column(name = "change_log_id")
	private String changeLogId;
	/**
	 *变更动作：创建、更新
	 */
	@Column(name = "event")
	private String event;
	/**
	 *属性类型(昵称、设置)
	 */
	@Column(name = "attr_type")
	private String attrType;
	/**
	 *旧值
	 */
	@Column(name = "old_value")
	private String oldValue;
	/**
	 *新值
	 */
	@Column(name = "new_value")
	private String newValue;
	/**
	 *创建时间
	 */
	@Column(name = "created_at")
	private Date createdAt;
	/**
	 *更新时间
	 */
	@Column(name = "updated_at")
	private Date updatedAt;

}