package cn.caijiajia.user.zhx.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.zhx.domain.ZhxUser;
import cn.caijiajia.user.zhx.mapper.ZhxUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 数据访问对象类，用于处理与 {@link ZhxUser} 相关的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class ZhxUserDao {
    private final ZhxUserMapper zhxUserMapper;

    /**
     * 根据用户ID查找用户信息。
     *
     * @param uid 用户ID
     * @return 找到的 {@link ZhxUser} 对象，如果未找到则返回 null
     */
    public ZhxUser findByUid(String uid) {
        Condition<ZhxUser> condition = new Condition<>(ZhxUser.class);
        condition.and().andEqual(ZhxUser::getUid, uid);
        return zhxUserMapper.findOne(condition);
    }

    /**
     * 新增
     * @param userNew 用户信息
     */
    public void save(ZhxUser userNew) {
        zhxUserMapper.save(userNew);
    }

    /**
     * 按主键更新
     *
     * @param user 用户信息
     */
    public void updateByPrimaryKeyHints(ZhxUser user, Hints hints) {
        zhxUserMapper.updateByPrimaryKeyHints(user, hints);
    }
}
