package cn.caijiajia.customercenter.migration.personas.repository;

import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * @author 黄昊
 * @date 2024/6/28 10:45 AM
 */
@Repository
public class UserRepo extends BaseRepository<User, UserMapper> {

    public User getUser(String uid) {
        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, uid);
        return this.baseMapper.findOne(condition);
    }
}
