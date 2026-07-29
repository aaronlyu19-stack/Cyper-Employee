package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.LendTrialRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借款试算纪录Repository
 *
 * @author liuchenglong
 * @date 2025-02-20 15:14
 */
@Repository
@RequiredArgsConstructor
public class LendTrialRecordRepository extends BaseRepository {

    private final LendTrialRecordMapper lendTrialRecordMapper;

    /**
     * 根据渠道和用户ID查询最近一条借款试算记录
     *
     * @param channel      渠道
     * @param uid          用户uid
*    * @param lendTrialStatus
     * @param chooseEquity 是否选择权益
     * @return 最近一条借款试算记录
     */
    public LendTrialRecord findLastByChannelAndUid(String channel, String uid, LendTrialStatus lendTrialStatus, Indicator chooseEquity) {
        return super.apply(() -> {
            Condition<LendTrialRecord> condition = new Condition<>(LendTrialRecord.class);
            condition.and()
                    .andEqual(LendTrialRecord::getChannel, channel)
                    .andEqual(LendTrialRecord::getUid, uid);
            if (Indicator.isTrue(chooseEquity)) {
                condition.and().andIsNotNull(LendTrialRecord::getEquityToken);
            }
            if (lendTrialStatus != null) {
                condition.and().andEqual(LendTrialRecord::getLendTrialStatus, lendTrialStatus);
            }
            List<LendTrialRecord> lendRecordList = lendTrialRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("created_at", Direction.DESC).limit(1));
            return findFirst(lendRecordList);
        });
    }

    /**
     * 保存借款试算记录
     *
     * @param lendTrialRecord 借款试算记录
     */
    public void save(LendTrialRecord lendTrialRecord) {
        super.apply(() -> {
            lendTrialRecord.setCreatedAt(LocalDateTime.now());
            lendTrialRecord.setUpdatedAt(LocalDateTime.now());
            final int num = lendTrialRecordMapper.save(lendTrialRecord);
            ValidateUtil.checkArgument(num == 1, "保存借款试算记录失败");
        });
    }

    /**
     * 根据试算流水号获取指定的试算记录
     *
     * @param channelLendTrialSerial 试算流水号
     * @param channel                渠道
     * @return 指定的试算记录
     */
    public LendTrialRecord findRecordByTrialSerial(String channelLendTrialSerial, String channel) {
        return super.apply(() -> {
            Condition<LendTrialRecord> condition = new Condition<>(LendTrialRecord.class);
            condition.and()
                    .andEqual(LendTrialRecord::getChannel, channel)
                    .andEqual(LendTrialRecord::getChannelLendTrialSerial, channelLendTrialSerial);
            List<LendTrialRecord> lendRecordList = lendTrialRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("created_at", Direction.DESC));
            return findFirst(lendRecordList);
        });
    }
}
