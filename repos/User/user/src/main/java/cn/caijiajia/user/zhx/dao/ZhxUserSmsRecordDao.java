package cn.caijiajia.user.zhx.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.zhx.domain.ZhxUserSmsRecord;
import cn.caijiajia.user.zhx.mapper.ZhxUserSmsRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据访问对象类，用于处理与 {@link ZhxUserSmsRecord} 相关的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class ZhxUserSmsRecordDao {
    private final ZhxUserSmsRecordMapper userSmsRecordMapper;

    /**
     * 根据条件和提示查找所有短信记录。
     *
     * @param condition 查询条件，类型为 {@link Condition<ZhxUserSmsRecord>}
     * @param hints     查询提示，类型为 {@link Hints<ZhxUserSmsRecord>}
     * @return 符合条件的短信记录列表，类型为 {@link List<ZhxUserSmsRecord>}
     */
    public List<ZhxUserSmsRecord> findAllByConditionHints(Condition<ZhxUserSmsRecord> condition, Hints<ZhxUserSmsRecord> hints) {
        return userSmsRecordMapper.findAllByConditionHints(condition, hints);
    }

    public ZhxUserSmsRecord findByMsgId(String msgId) {
        Condition<ZhxUserSmsRecord> condition = new Condition<>(ZhxUserSmsRecord.class);
        condition.and().andEqual(ZhxUserSmsRecord::getMsgId, msgId);
        return userSmsRecordMapper.findOne(condition);
    }

    public void updateByPrimaryKeyHints(ZhxUserSmsRecord smsRecord, Hints hints) {
        userSmsRecordMapper.updateByPrimaryKeyHints(smsRecord, hints);
    }

    public void save(ZhxUserSmsRecord smsRecord) {
        userSmsRecordMapper.save(smsRecord);
    }
}
