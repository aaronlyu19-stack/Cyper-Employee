package cn.caijiajia.user.xd.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.xd.domain.XdUser;
import cn.caijiajia.user.xd.mapper.XdUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 数据访问对象类，用于处理与 {@link XdUser} 相关的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class XdUserDao {
    private final XdUserMapper xdUserMapper;

    /**
     * 根据用户ID查找用户信息。
     *
     * @param uid 用户ID
     * @return 找到的 {@link XdUser} 对象，如果未找到则返回 null
     */
    public XdUser findByUid(String uid) {
        Condition<XdUser> condition = new Condition<>(XdUser.class);
        condition.and().andEqual(XdUser::getUid, uid);
        return xdUserMapper.findOne(condition);
    }

    /**
     * 新增
     * @param userNew 用户信息
     */
    public void save(XdUser userNew) {
        xdUserMapper.save(userNew);
    }

    /**
     * 按主键更新
     * @param user user
     * @param hints hints
     */
    public void updateByPrimaryKeyHints(XdUser user, Hints hints) {
        xdUserMapper.updateByPrimaryKeyHints(user, hints);
    }
}
