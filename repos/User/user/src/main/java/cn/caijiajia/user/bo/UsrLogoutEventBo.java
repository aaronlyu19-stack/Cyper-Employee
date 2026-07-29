package cn.caijiajia.user.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 退出登录事件bo
 * @author : zds
 * @date : 2024/6/13 15:05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsrLogoutEventBo {
	private String uid;
	private String appName;
	private String sessionId;
	private Date logOutAt;
}
