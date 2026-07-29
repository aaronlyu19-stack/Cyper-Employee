package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * 查询用户注册信息
 * @author : zds
 * @date : 2024/6/25 11:01
 */
@Data
public class QueryUserRegistryReq {
	/**
	 * uid
	 */
	private String uid;
	/**
	 * 手机号
	 */
	private String mobile;
	/**
	 * 是否查询所有状态
	 */
	private boolean queryAllStatus = false;
}
