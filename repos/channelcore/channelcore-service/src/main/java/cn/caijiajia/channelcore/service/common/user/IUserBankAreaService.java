package cn.caijiajia.channelcore.service.common.user;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.User;

public interface IUserBankAreaService extends User{

	/**
	 * <strong>添加用户所选择资金区域地址</strong>
	 * ** 重复的区域地址添加不成功
	 * @return
	 */
	int addNonRepeatBankArea(UserInfo userInfo , String bankArea);
}
