package cn.caijiajia.user.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.user.domain.UserChangeLog;
import cn.caijiajia.user.mapper.UserChangeLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * 用户信息变更
 *
 * @author : zds
 * @date : 2025/5/29 19:40
 */
@Repository
public class UserChangeLogDao {
	@Autowired
	private UserChangeLogMapper userChangeLogMapper;

	/**
	 * 保存
	 * @param userChangeLog userChangeLog
	 */
	public void save(UserChangeLog userChangeLog) {
		userChangeLogMapper.save(userChangeLog);
	}

	/**
	 * 根据attrType、newValue、userEvent、大于createdAt，查找数据
	 *
	 * @param attrType  属性类型
	 * @param newValue  新值
	 * @param userEvent 触发事件
	 * @param createdAt 创建时间
	 * @return 用户信息变更列表
	 */
	public List<UserChangeLog> findByTypeNewValueEventCreateAtGreater(String attrType, String newValue, String userEvent, Date createdAt) {
		Condition<UserChangeLog> condition = new Condition<>(UserChangeLog.class);
		condition.and()
				.andEqual(UserChangeLog::getAttrType, attrType)
				.andEqual(UserChangeLog::getNewValue, newValue)
				.andEqual(UserChangeLog::getUserEvent, userEvent)
				.andGreaterThan(UserChangeLog::getCreatedAt, createdAt);
		return userChangeLogMapper.findAllByCondition(condition);
	}

	/**
	 * 根据attrType、newValue 查询changeLog
	 *
	 * @param attrType attrType
	 * @param newValue newValue
	 * @return List<UserChangeLog>
	 */
	public List<UserChangeLog> findByTypeNewValue(String attrType, String newValue) {
		Condition<UserChangeLog> condition = new Condition<>(UserChangeLog.class);
		condition.and()
				.andEqual(UserChangeLog::getAttrType, attrType)
				.andEqual(UserChangeLog::getNewValue, newValue);
		return userChangeLogMapper.findAllByCondition(condition);
	}


}
