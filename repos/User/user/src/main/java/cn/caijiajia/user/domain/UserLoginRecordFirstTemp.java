package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * @author : zds
 * @date : 2022/7/18 下午 2:01
 */
@Data
public class UserLoginRecordFirstTemp {
	private Long id;

	private String uid;

	private String cjjId;

	private String appName;

	private String osName;

	private String imei;

	private Date createdAt;

	private Date updatedAt;
}