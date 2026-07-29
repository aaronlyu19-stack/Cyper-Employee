package cn.caijiajia.user.zhx.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.zhx.domain.ZhxUserRegistry;
import cn.caijiajia.user.zhx.mapper.ZhxUserRegistryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据访问对象类，用于处理 {@link ZhxUserRegistry} 实体的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class ZhxUserRegistryDao {
    /**
     * {@link ZhxUserRegistryMapper} 实例，用于执行数据库操作。
     */
    private final ZhxUserRegistryMapper zhxUserRegistryMapper;

    /**
     * 根据用户ID查找 {@link ZhxUserRegistry} 实体。
     *
     * @param uid 用户ID
     * @return 找到的 {@link ZhxUserRegistry} 实体，如果未找到则返回 null
     */
    public ZhxUserRegistry findByUid(String uid) {
        Condition<ZhxUserRegistry> condition = new Condition<>(ZhxUserRegistry.class);
        condition.and().andEqual(ZhxUserRegistry::getUid, uid);
        return zhxUserRegistryMapper.findOne(condition);
    }

    /**
     * 根据手机号查找最近创建的 {@link ZhxUserRegistry} 实体。
     *
     * @param mobile 手机号
     * @return 最近创建的 {@link ZhxUserRegistry} 实体，如果未找到则返回 null
     */
    public ZhxUserRegistry findLatestCreatedByMobile(String mobile) {
        Condition<ZhxUserRegistry> condition = new Condition<>(ZhxUserRegistry.class);
        condition.and().andEqual(ZhxUserRegistry::getMobile, mobile);
        Hints<ZhxUserRegistry> hints = new Hints<>();
        hints.addSort(ZhxUserRegistry::getCreatedAt, Direction.DESC);
        List<ZhxUserRegistry> allByConditionHints = zhxUserRegistryMapper.findAllByConditionHints(condition, hints);
        return allByConditionHints.size() > 0 ? allByConditionHints.get(0) : null;
    }

    /**
     * 保存 {@link ZhxUserRegistry} 实体到数据库。
     *
     * @param userRegistryNew 要保存的 {@link ZhxUserRegistry} 实体
     */
    public void save(ZhxUserRegistry userRegistryNew) {
        zhxUserRegistryMapper.save(userRegistryNew);
    }

    /**
     * 更新 {@link ZhxUserRegistry} 实体到数据库。
     * @param registry 要更新的 {@link ZhxUserRegistry} 实体
     */
    public void updateByPrimaryKey(ZhxUserRegistry registry) {
        zhxUserRegistryMapper.updateByPrimaryKey(registry);
    }
}
