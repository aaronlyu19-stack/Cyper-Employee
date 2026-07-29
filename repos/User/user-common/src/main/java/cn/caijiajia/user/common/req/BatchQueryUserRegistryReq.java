package cn.caijiajia.user.common.req;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 根据uid、手机号批量查询用户信息
 * @author : zds
 * @date : 2024/6/25 11:19
 */
@Data
public class BatchQueryUserRegistryReq {
	/**
	 * 批量的Uid
	 */
	private List<String> uids = new ArrayList<>();

	/**
	 * 批量手机号
	 */
	private List<String> mobiles = new ArrayList<>();

	/**
	 * 是否查询所有状态 默认：否
	 */
	private boolean queryAllStatus = false;
}
