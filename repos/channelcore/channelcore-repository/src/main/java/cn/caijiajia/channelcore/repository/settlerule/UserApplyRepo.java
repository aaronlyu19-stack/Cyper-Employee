package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.mapper.BusUserApplyMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class UserApplyRepo extends BaseRepository<UserApply, BusUserApplyMapper> {

    public UserApply findOneByUid(String uid){
        Condition<UserApply> condition = new Condition<>(UserApply.class);
        condition.and().andEqual(UserApply::getUid, uid);
        return findOne(condition);
    }

    public UserApply findByUidAndChannel(String channel, String uid) {
        Condition<UserApply> condition = new Condition<>(UserApply.class);
        condition.and().andEqual(UserApply::getUid, uid).andEqual(UserApply::getChannel, channel);
        return findOne(condition);
    }

    /**
     * ¡
     * @param channel 渠道
     * @param cuid cuid
     * @return UserApply
     */
    public UserApply findByCuidAndChannel(String channel, String cuid) {
        Condition<UserApply> condition = new Condition<>(UserApply.class);
        condition.and().andEqual(UserApply::getCuid, cuid).andEqual(UserApply::getChannel, channel);
        return findOne(condition);
    }

    /**
     * 根据进件流水号查询授信记录
     *
     * @param channel 渠道
     * @param lawId   进件流水号
     * @return UserApply 进件记录
     */
    public UserApply findByLawIdAndChannel(String channel, String lawId) {
        Condition<UserApply> condition = new Condition<>(UserApply.class);
        condition.and().andEqual(UserApply::getLawid, lawId).andEqual(UserApply::getChannel, channel);
        return findOne(condition);
    }

    /**
     * 删除授信记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @param lawId   进件流水号
     */
    public void deleteByUid(String channel, String uid, String lawId) {
        Condition<UserApply> condition = new Condition<>(UserApply.class);
        condition.and()
                .andEqual(UserApply::getUid, uid)
                .andEqual(UserApply::getChannel, channel)
                .andEqual(UserApply::getLawid, lawId);
        delete(condition);
    }
}
