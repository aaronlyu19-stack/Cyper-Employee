package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.BindCardRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 绑卡操作mysql
 *
 * @author 黄士民
 * @date 2025/1/18 18:57
 */
@Repository
public class BindCardRecordRepository extends BaseRepository {

    @Autowired
    private BindCardRecordMapper bindCardRecordMapper;

    /**
     * 根据渠道和用户id和绑卡流水查询绑卡记录
     *
     * @param channel        必传
     * @param cuid           非必传
     * @param bindCardSerial 必传
     * @return BindCardRecord
     */
    public BindCardRecord findByChannelAndCuidAndBindCardSerial(String channel, String cuid, String bindCardSerial) {
        return super.apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and()
                    .andEqual(BindCardRecord::getChannel, channel)
                    .andEqual(BindCardRecord::getRequestSerial, bindCardSerial);
            Optional.ofNullable(cuid).ifPresent(u -> condition.and().andEqual(BindCardRecord::getCuid, u));
            final List<BindCardRecord> bindCardRecords = bindCardRecordMapper.findAllByConditionHints(condition, new Hints<BindCardRecord>().addSort(BindCardRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(bindCardRecords);
        });
    }

    /**
     * 保存绑卡申请记录
     *
     * @param bindCardRecord 绑卡申请记录
     */
    public void save(BindCardRecord bindCardRecord) {
        super.apply(() -> {
            bindCardRecord.setCreatedAt(LocalDateTime.now());
            bindCardRecord.setUpdatedAt(LocalDateTime.now());
            bindCardRecord.setMessage(StringUtils.substring(bindCardRecord.getMessage(), 0, 2000));
            final int num = bindCardRecordMapper.save(bindCardRecord);
            ValidateUtil.checkArgument(num == 1, "保存绑卡记录失败");
        });
    }

    /**
     * 根据渠道 + 卡号 找到最近一次的绑卡记录
     *
     * @param channel       渠道
     * @param cuid          渠道用户id
     * @param bindCardNo    卡号
     * @param bindCardScene 绑卡场景
     * @return BindCardRecord
     */
    public BindCardRecord findLastRecord(String channel, String cuid, String bindCardNo, BindCardScene bindCardScene) {
        return super.apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and()
                    .andEqual(BindCardRecord::getChannel, channel)
                    .andEqual(BindCardRecord::getBankCardNo, bindCardNo);
            Optional.ofNullable(cuid).ifPresent(u -> condition.and().andEqual(BindCardRecord::getCuid, u));
            Optional.ofNullable(bindCardScene).ifPresent(s -> condition.and().andEqual(BindCardRecord::getBindCardScene, s));
            final List<BindCardRecord> bindCardRecords = bindCardRecordMapper.findAllByConditionHints(condition,
                    new Hints<BindCardRecord>().addSort(BindCardRecord::getCreatedAt, Direction.DESC));
            return super.findFirst(bindCardRecords);
        });
    }

    /**
     * 根据id更新绑卡记录
     *
     * @param bindCardRecord 绑卡记录
     */
    public void updateByPrimaryKey(BindCardRecord bindCardRecord) {
        apply(() -> {
            bindCardRecord.setUpdatedAt(LocalDateTime.now());
            bindCardRecord.setMessage(StringUtils.substring(bindCardRecord.getMessage(), 0, 2000));
            final int num = bindCardRecordMapper.updateByPrimaryKey(bindCardRecord);
            ValidateUtil.checkArgument(num == 1, "更新绑卡记录失败");
        });
    }

    /**
     * 绑卡验证环节，更具channel + bindCardSerial查询绑卡记录
     *
     * @param channel        渠道
     * @param bindCardSerial 绑卡流水号
     * @return BindCardRecord
     */
    public BindCardRecord findByChannelAndBindCardSerial(String channel, String bindCardSerial) {
        return apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and()
                    .andEqual(BindCardRecord::getChannel, channel)
                    .andEqual(BindCardRecord::getRequestSerial, bindCardSerial);

            return bindCardRecordMapper.findOne(condition);
        });
    }

    /**
     * 绑卡验证环节，更具channel + transSerial查询绑卡记录
     *
     * @param channel     渠道
     * @param transSerial 验证流水号
     * @return BindCardRecord
     */
    public BindCardRecord findByChannelAndTransSerial(String channel, String transSerial) {
        return apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and()
                    .andEqual(BindCardRecord::getChannel, channel)
                    .andEqual(BindCardRecord::getTransSerial, transSerial);

            return bindCardRecordMapper.findOne(condition);
        });
    }

    /**
     * 根据渠道和渠道用户ID查询绑卡记录
     *
     * @param channel       渠道
     * @param cuid          渠道用户ID
     * @param bindCardScene 绑卡场景（为空，则不过滤场景）
     * @param signStatus    绑卡状态（为空，则不过滤状态）
     * @return 绑卡记录
     */
    public List<BindCardRecord> findByChannelAndCuid(String channel, String cuid,
                                                    BindCardScene bindCardScene, SignStatus signStatus) {
        return apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and()
                    .andEqual(BindCardRecord::getChannel, channel)
                    .andEqual(BindCardRecord::getCuid, cuid);
            Optional.ofNullable(bindCardScene)
                    .ifPresent(u -> condition.and().andEqual(BindCardRecord::getBindCardScene, bindCardScene));
            Optional.ofNullable(signStatus)
                    .ifPresent(u -> condition.and().andEqual(BindCardRecord::getSignStatus, signStatus));
            return bindCardRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 更新用户uid
     *
     * @param uid    用户uid
     * @param idList 绑卡主键ID
     */
    public void updateUidByPrimaryKey(String uid, List<Long> idList) {
        apply(() -> {
            Condition<BindCardRecord> condition = new Condition<>(BindCardRecord.class);
            condition.and().andIn(BindCardRecord::getId, idList);

            BindCardRecord updateBindCard = new BindCardRecord().setUid(uid);
            bindCardRecordMapper.update(updateBindCard, condition);
        });
    }
}
