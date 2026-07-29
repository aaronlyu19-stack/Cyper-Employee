package cn.caijiajia.customercenter.migration.personas.repository;

import cn.caijiajia.customercenter.migration.personas.mapper.UserDelMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserDel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * @author 黄昊
 * @date 2024/7/3 2:10 PM
 */
@Repository
public class UserDelRepo extends BaseRepository<UserDel, UserDelMapper> {

    public UserDel getUserDel(String uid) {
        Condition<UserDel> condition = new Condition<>(UserDel.class);
        condition.and().andEqual(UserDel::getUid, uid);
        return this.baseMapper.findOne(condition);
    }
}
