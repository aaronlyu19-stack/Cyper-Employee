package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.UserCloseRecord;
import cn.caijiajia.channelcore.repository.mapper.UserCloseRecordMapper;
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
     *
     * @param channel  渠道
     * @param serialNo 渠道用户uid
     * @return 用户信息
     */
    public UserCloseRecord findOneBySerialAndChannel(String channel, String serialNo) {
        Condition<UserCloseRecord> condition = new Condition<>(UserCloseRecord.class);
        condition.and().andEqual(UserCloseRecord::getChannel, channel).andEqual(UserCloseRecord::getRequestSerial, serialNo);
        return findOne(condition);

    }

    /**
     * 更新用户注销状态
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param sourceStatus  源状态
     * @param status        状态
     * @param code          错误码
     * @param errorMessage  错误信息
     */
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

    /**
     * 插入用户注销记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param uid           用户id
     * @param openId        渠道用户id
     * @param status        注销状态
     */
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
