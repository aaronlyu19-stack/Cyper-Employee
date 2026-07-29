package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.mapper.BusUserApplyLogMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class UserApplyLogRepo extends BaseRepository<UserApplyLog, BusUserApplyLogMapper> {

    public UserApplyLog findOneByUid(String uid){
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        condition.and().andEqual(UserApplyLog::getUid, uid);
        return findOne(condition);
    }

    /**
     * 根据申请号查询授信申请记录
     * @param channel 渠道
     * @param applyNo 申请号
     * @return 申请对象
     */
    public UserApplyLog findOneByApplyNo(String channel, String applyNo) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        condition.and().andEqual(UserApplyLog::getChannel, channel)
                .andEqual(UserApplyLog::getSerial, applyNo);
        return findOne(condition);
    }

    /**
     * 根据申请号查询授信申请记录
     * @param lawId 申请号
     * @return 申请对象
     */
    public UserApplyLog findOneByLawId(String lawId) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        condition.and()
                .andEqual(UserApplyLog::getLawId, lawId);
        return findOne(condition);
    }

    /**
     * 根据
     *
     * @param openId
     * @param uid
     * @param handlingStatus
     * @return
     */

    public List<UserApplyLog> findOneByApplyNoList(String openId, String uid, List<String> handlingStatus) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        if (StringUtils.isNotBlank(openId)) {
            condition.and().andEqual(UserApplyLog::getCuid, openId);
        }
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(UserApplyLog::getUid, uid);
        }
        if (!CollectionUtils.isEmpty(handlingStatus)) {
            condition.and().andIn(UserApplyLog::getStatus, handlingStatus);
        }
        return findAllByCondition(condition);
    }


    /**
     * 更新授信申请记录状态
     *
     * @param applyNo          申请号
     * @param channel          渠道
     * @param sourceStatus 源状态
     * @param userApplyLog     授信申请记录
     */
    public void updateApplyLogStatus(String applyNo, String channel, String sourceStatus, UserApplyLog userApplyLog) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(UserApplyLog::getChannel, channel);
        }
        if (StringUtils.isNotBlank(applyNo)) {
            condition.and().andEqual(UserApplyLog::getSerial, applyNo);
        }
        if (StringUtils.isNotBlank(sourceStatus)) {
            condition.and().andEqual(UserApplyLog::getStatus, sourceStatus);
        }
        update(userApplyLog, condition);
    }


    /**
     * 更新授信申请记录信息
     *
     * @param applyNo          申请号
     * @param channel          渠道
     * @param userApplyLog     授信申请记录
     */
    public void updateApplyLog(String applyNo, String channel, UserApplyLog userApplyLog) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(UserApplyLog::getChannel, channel);
        }
        if (StringUtils.isNotBlank(applyNo)) {
            condition.and().andEqual(UserApplyLog::getSerial, applyNo);
        }
        update(userApplyLog, condition);
    }

    /**
     * 查询需要处理的数据
     *
     * @param jobCommonBo job参数
     * @return 授信记录
     */
    public List<UserApplyLog> queryHandleData(JobCommonBo jobCommonBo) {
        Condition<UserApplyLog> condition = new Condition<>(UserApplyLog.class);
        if (!CollectionUtils.isEmpty(jobCommonBo.getBizSerials())) {
            condition.and().andIn(UserApplyLog::getSerial, jobCommonBo.getBizSerials());
        }
        Hints<UserApplyLog> hints = new Hints<UserApplyLog>().limit(jobCommonBo.getLimtCnt());
        hints.addSort("id", Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }
}
