package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.repository.mapper.UserMapper;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 用户映射存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class UserRepository extends BaseRepository {

    @Autowired
    private UserMapper userMapper;

    /**
     * 保存用户映射
     *
     * @param userMapping 用户映射
     */
    public void save(UserMapping userMapping) {
        super.apply(() -> {
            userMapping.setClosed(Indicator.N);
            userMapping.setCreatedAt(LocalDateTime.now());
            userMapping.setUpdatedAt(LocalDateTime.now());
            final int i = userMapper.save(userMapping);
            ValidateUtil.checkArgument(i == 1, "保存用户映射失败");
        });
    }

    /**
     * 用户注销
     *
     * @param channel 渠道
     * @param uid     数禾用户id
     */
    public void closed(String channel, String uid) {
        super.apply(() -> {
            final UserMapping userMapping = this.findByChannelAndUidWithoutNull(channel, uid);
            userMapping.setClosed(Indicator.Y);
            userMapping.setUpdatedAt(LocalDateTime.now());
            final int i = userMapper.updateByPrimaryKey(userMapping);
            ValidateUtil.checkArgument(i == 1, "用户注销失败");
        });
    }

    /**
     * 根据渠道、uid查询用户映射
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return 用户映射
     */
    public UserMapping findByChannelAndUid(String channel, String uid) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getUid, uid)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据uid查询用户映射
     *
     * @param uid 内部用户id
     * @return 用户映射
     */
    public List<UserMapping> findListByUid(String uid) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getUid, uid)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            return userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 根据渠道、cuid和手机号查询用户映射
     *
     * @param channel 渠道
     * @param cuid    渠道用户id
     * @param mobile  手机号
     * @return 用户映射
     */
    public UserMapping findByChannelAndCuidAndMobile(String channel, String cuid, String mobile) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getCuid, cuid)
                    .andEqual(UserMapping::getMobile, mobile)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据渠道、cuid查询用户映射
     *
     * @param channel 渠道
     * @param cuid    渠道用户id
     * @return 用户映射
     */
    public UserMapping findByChannelAndCuid(String channel, String cuid) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getCuid, cuid)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据渠道、cuid查询用户映射
     *
     * @param channel 渠道
     * @param cuid    渠道用户id
     * @return 用户映射
     */
    public UserMapping findByChannelAndCuidWithClosed(String channel, String cuid) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getCuid, cuid)
                    ;
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getId, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据渠道、uid查询用户映射
     *
     * @param channel 渠道
     * @param uid     数禾用户id
     * @return 用户映射
     */
    public UserMapping findByChannelAndUidWithoutNull(String channel, String uid) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getUid, uid)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            return userMapper.findSingle(condition);
        });
    }

    /**
     * 根据渠道、身份证md5查询用户映射
     *
     * @param channel 渠道
     * @param idNoMd5 用户身份证md5
     * @return 用户映射
     */
    public UserMapping findByChannelAndIdNoMd5(String channel, String idNoMd5) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getIdNoMd5, idNoMd5)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据渠道、身份证md5查询用户映射
     *
     * @param channel   渠道
     * @param mobileMd5 手机号md5
     * @return 用户映射
     */
    public UserMapping findByChannelAndMobileMd5(String channel, String mobileMd5) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getMobileMd5, mobileMd5)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据渠道、姓名+身份证md5查询用户映射
     *
     * @param channel     渠道
     * @param nameIdNoMd5 姓名+身份证md5
     * @return 用户映射
     */
    public UserMapping findByChannelAndNameIdNoMd5(String channel, String nameIdNoMd5) {
        return super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getNameIdNoMd5, nameIdNoMd5)
                    .andEqual(UserMapping::getClosed, Indicator.N);
            final List<UserMapping> userMappingList = userMapper.findAllByConditionHints(condition, new Hints<UserMapping>().addSort(UserMapping::getUpdatedAt, Direction.DESC));
            return super.findFirst(userMappingList);
        });
    }

    /**
     * 根据id更新数据
     *
     * @param updateUserMapping
     */
    public void updateByPrimaryKey(UserMapping updateUserMapping) {
        super.apply(() -> userMapper.updateByPrimaryKey(updateUserMapping));
    }

    /**
     * 更改手机号
     *
     * @param channel 渠道
     * @param uid     数禾用户id
     * @param mobile     手机号
     */
    public void updateMobile(String channel, String uid, String mobile) {
        super.apply(() -> {
            Condition<UserMapping> condition = new Condition<>(UserMapping.class);
            condition.and()
                    .andEqual(UserMapping::getChannel, channel)
                    .andEqual(UserMapping::getUid, uid);
            return userMapper.update(new UserMapping().setMobile(mobile),condition);
        });
    }
    /**
     * 数据不存在时，保存用户映射数据
     *
     * @param userMapping 用户映射
     */
    public void saveIfAbsent(UserMapping userMapping) {
        if (userMapping == null) {
            return;
        }
        super.apply(() -> {
            UserMapping userMappingByChannelAndUid = findByChannelAndUid(userMapping.getChannel(), userMapping.getUid());
            if (userMappingByChannelAndUid == null) {
                save(userMapping);
            }
        });
    }
}
