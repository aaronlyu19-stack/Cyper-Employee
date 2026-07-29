package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * 删除用户备份表
 * @author : zds
 * @date : 2024/6/22 15:31
 */
@Data
public class UserDeletedBackup {
	/**
	 * 自增主键
	 */
	private Long id;

	/**
	 * 用户手机号
	 */
	private String mobile;

	/**
	 * UUID类型的用户ID
	 */
	private String uid;

	/**
	 * 操作人UID
	 */
	private String operatorUid;

	/**
	 * 注册时间
	 */
	private Date registerAt;

	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 更新时间
	 */
	private Date updatedAt;
}