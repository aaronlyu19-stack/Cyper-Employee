package cn.caijiajia.user.xd.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.xd.domain.XdUserSmsRecord;
import cn.caijiajia.user.xd.mapper.XdUserSmsRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据访问对象类，用于处理与 {@link XdUserSmsRecord} 相关的数据库操作。
 */
@Service
@RequiredArgsConstructor
public class XdUserSmsRecordDao {
    private final XdUserSmsRecordMapper userSmsRecordMapper;

    /**
     * 根据条件和提示查找所有短信记录。
     *
     * @param condition 查询条件，类型为 {@link Condition< XdUserSmsRecord >}
     * @param hints     查询提示，类型为 {@link Hints< XdUserSmsRecord >}
     * @return 符合条件的短信记录列表，类型为 {@link List< XdUserSmsRecord >}
     */
    public List<XdUserSmsRecord> findAllByConditionHints(Condition<XdUserSmsRecord> condition, Hints<XdUserSmsRecord> hints) {
        return userSmsRecordMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * findByMsgId
     * @param msgId msgId
     * @return XdUserSmsRecord
     */
    public XdUserSmsRecord findByMsgId(String msgId) {
        Condition<XdUserSmsRecord> condition = new Condition<>(XdUserSmsRecord.class);
        condition.and().andEqual(XdUserSmsRecord::getMsgId, msgId);
        return userSmsRecordMapper.findOne(condition);
    }

    /**
     * updateByPrimaryKeyHints
     * @param smsRecord smsRecord
     * @param hints hints
     */
    public void updateByPrimaryKeyHints(XdUserSmsRecord smsRecord, Hints hints) {
        userSmsRecordMapper.updateByPrimaryKeyHints(smsRecord, hints);
    }

    /**
     * save
     * @param smsRecord smsRecord
     */
    public void save(XdUserSmsRecord smsRecord) {
        userSmsRecordMapper.save(smsRecord);
    }
}
