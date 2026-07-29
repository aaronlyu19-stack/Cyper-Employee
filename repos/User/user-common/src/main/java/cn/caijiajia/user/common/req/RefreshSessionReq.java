package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * @author : zds
 * @date : 2021/11/6 17:57
 */
@Data
public class RefreshSessionReq {
	private String uid;
	private String appName;
	private String longSessionId;
}
