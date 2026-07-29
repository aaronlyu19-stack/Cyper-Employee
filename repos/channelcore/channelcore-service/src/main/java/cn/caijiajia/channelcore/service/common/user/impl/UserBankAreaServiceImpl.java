package cn.caijiajia.channelcore.service.common.user.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserBankAreaWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserBankArea;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.common.user.IUserBankAreaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserBankAreaServiceImpl implements IUserBankAreaService{
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UserBankAreaWrapMapper userBankAreaWrapMapper;
	
	@Override
	public int addNonRepeatBankArea(UserInfo userInfo , String bankArea) {
		List<UserBankArea> bankAreas = userBankAreaWrapMapper
				.findAllOrderIdByUidAndBankArea(userInfo.getUid(), bankArea);
		if (bankAreas == null || bankAreas.isEmpty()) {
			UserBankArea record = new UserBankArea();
			record.setUid(userInfo.getUid());
			record.setBankArea(bankArea);
			record.setChannel(userInfo.getChannel());
			record.setCuid(userInfo.getCuid());
			return userBankAreaWrapMapper.insertSelective(record);
		}
		return 0;
	}
}
