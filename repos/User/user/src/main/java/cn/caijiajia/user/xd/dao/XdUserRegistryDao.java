package cn.caijiajia.user.xd.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.xd.domain.XdUserRegistry;
import cn.caijiajia.user.xd.mapper.XdUserRegistryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据访问对象类，用于处理 {@link XdUserRegistry} 实体的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class XdUserRegistryDao {
    /**
     * {@link XdUserRegistryMapper} 实例，用于执行数据库操作。
     */
    private final XdUserRegistryMapper xdUserRegistryMapper;

    /**
     * 根据用户ID查找 {@link XdUserRegistry} 实体。
     *
     * @param uid 用户ID
     * @return 找到的 {@link XdUserRegistry} 实体，如果未找到则返回 null
     */
    public XdUserRegistry findByUid(String uid) {
        Condition<XdUserRegistry> condition = new Condition<>(XdUserRegistry.class);
        condition.and().andEqual(XdUserRegistry::getUid, uid);
        return xdUserRegistryMapper.findOne(condition);
    }

    /**
     * 根据手机号查找最近创建的 {@link XdUserRegistry} 实体。
     *
     * @param mobile 手机号
     * @return 最近创建的 {@link XdUserRegistry} 实体，如果未找到则返回 null
     */
    public XdUserRegistry findLatestCreatedByMobile(String mobile) {
        Condition<XdUserRegistry> condition = new Condition<>(XdUserRegistry.class);
        condition.and().andEqual(XdUserRegistry::getMobile, mobile);
        Hints<XdUserRegistry> hints = new Hints<>();
        hints.addSort(XdUserRegistry::getCreatedAt, Direction.DESC);
        List<XdUserRegistry> allByConditionHints = xdUserRegistryMapper.findAllByConditionHints(condition, hints);
        return allByConditionHints.size() > 0 ? allByConditionHints.get(0) : null;
    }

    /**
     * 保存 {@link XdUserRegistry} 实体到数据库。
     *
     * @param userRegistryNew 要保存的 {@link XdUserRegistry} 实体
     */
    public void save(XdUserRegistry userRegistryNew) {
        xdUserRegistryMapper.save(userRegistryNew);
    }

    /**
     * 更新 {@link XdUserRegistry} 实体到数据库。
     * @param registry 要更新的 {@link XdUserRegistry} 实体
     */
    public void updateByPrimaryKey(XdUserRegistry registry) {
        xdUserRegistryMapper.updateByPrimaryKey(registry);
    }
}
