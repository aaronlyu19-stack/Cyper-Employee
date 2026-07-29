package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.CardUserMapper;
import cn.caijiajia.customercenter.migration.card.po.User;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * @author 黄昊
 * @date 2024/8/29 12:08 PM
 */
@Repository
public class CardUserRepo extends BaseRepository<User, CardUserMapper> {

    /**
     * by uid查询用户信息
     *
     * @param uid 用户id
     * @return 用户信息
     */
    public User getUserByUid(String uid) {
        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, uid);
        return this.baseMapper.findOne(condition);
    }
}
