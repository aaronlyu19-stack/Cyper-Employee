package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.UserCloseRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.UserCloseRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import io.micrometer.core.instrument.util.StringUtils;
import org.springframework.stereotype.Repository;


/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class UserCloseRepo extends BaseRepository<UserCloseRecord, UserCloseRecordMapper> {

    /**
     * 根据用户uid查询用户信息
     * @param channel 渠道
     * @param serialNo 渠道用户uid
     * @return 用户信息
     */
    public UserCloseRecord findOneBySerialAndChannel(String channel, String serialNo){
        Condition<UserCloseRecord> condition = new Condition<>(UserCloseRecord.class);
        condition.and().andEqual(UserCloseRecord::getChannel, channel).andEqual(UserCloseRecord::getRequestSerial, serialNo);
        return findOne(condition);

    }


    public void updateUserCloseStatus(String channel, String requestSerial, String sourceStatus, String status, String code, String errorMessage) {
        Condition<UserCloseRecord> condition = new Condition<>(UserCloseRecord.class);
        condition.and().andEqual(UserCloseRecord::getChannel, channel).andEqual(UserCloseRecord::getRequestSerial, requestSerial);
        if (StringUtils.isNotBlank(sourceStatus)) {
            condition.and().andEqual(UserCloseRecord::getStatus, sourceStatus);
        }
        UserCloseRecord userCloseRecord = new UserCloseRecord();
        userCloseRecord.setStatus(status);
        userCloseRecord.setCode(code);
        userCloseRecord.setMsg(errorMessage);
        update(userCloseRecord, condition);
    }

    public void insertUserCloseRecord(String channel, String requestSerial, String uid, String openId, String status) {
        UserCloseRecord userCloseRecord = new UserCloseRecord();
        userCloseRecord.setChannel(channel);
        userCloseRecord.setRequestSerial(requestSerial);
        userCloseRecord.setUid(uid);
        userCloseRecord.setCuid(openId);
        userCloseRecord.setStatus(status);
        save(userCloseRecord);
    }
}
