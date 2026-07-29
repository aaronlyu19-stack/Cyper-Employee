package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.CreditApplyRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 进件存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class CreditApplyRepository extends BaseRepository {

    @Autowired
    private CreditApplyRecordMapper creditApplyRecordMapper;

    /**
     * 保存进件记录
     *
     * @param creditApplyRecord 进件记录
     */
    public void save(CreditApplyRecord creditApplyRecord) {
        super.apply(() -> {
            creditApplyRecord.setCreatedAt(LocalDateTime.now());
            creditApplyRecord.setUpdatedAt(LocalDateTime.now());
            creditApplyRecord.setMessage(StringUtils.substring(creditApplyRecord.getMessage(), 0, 2000));
            final int i = creditApplyRecordMapper.save(creditApplyRecord);
            ValidateUtil.checkArgument(i == 1, "保存进件记录失败");
        });
    }

    /**
     * 更新进件记录
     *
     * @param creditApplyRecord 进件记录
     */
    public void updateCreditApplyRecord(CreditApplyRecord creditApplyRecord) {
        super.apply(() -> {
            creditApplyRecord.setUpdatedAt(LocalDateTime.now());
            creditApplyRecord.setMessage(StringUtils.substring(creditApplyRecord.getMessage(), 0, 2000));
            final int i = creditApplyRecordMapper.updateByPrimaryKey(creditApplyRecord);
            ValidateUtil.checkArgument(i == 1, "更新进件记录失败");
        });
    }

    /**
     * 根据渠道和请求流水号查询进件记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求流水号
     * @return 进件记录
     */
    public CreditApplyRecord findByChannelAndRequestSerial(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getRequestSerial, requestSerial)
            ;
            final List<CreditApplyRecord> creditApplyRecordList = creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(creditApplyRecordList);
        });
    }

    /**
     * 根据渠道和进件流水号查询进件记录
     *
     * @param channel 渠道
     * @param lawId   进件流水号
     * @return 进件记录
     */
    public CreditApplyRecord findByChannelAndLawId(String channel, String lawId) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getLawId, lawId)
            ;
            final List<CreditApplyRecord> creditApplyRecordList = creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(creditApplyRecordList);
        });
    }

    /**
     * 根据渠道和用户id查询进件成功记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 进件记录
     */
    public CreditApplyRecord findAcceptByChannelAndUid(String channel, String uid) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getUid, uid)
                    .andEqual(CreditApplyRecord::getCreditStatus, CreditApplyStatus.ACCEPTED)
            ;
            final List<CreditApplyRecord> creditApplyRecordList = creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(creditApplyRecordList);
        });
    }

    /**
     * 根据用户id查询进件成功记录
     *
     * @param uid     用户id
     * @return 进件记录
     */
    public List<CreditApplyRecord> findAcceptListByUid(String uid) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getUid, uid)
                    .andEqual(CreditApplyRecord::getCreditStatus, CreditApplyStatus.ACCEPTED)
            ;
            return creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 根据渠道和用户id查询最新进件记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 进件记录
     */
    public CreditApplyRecord findLatestByChannelAndUid(String channel, String uid) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getUid, uid)
            ;
            final List<CreditApplyRecord> creditApplyRecordList = creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(creditApplyRecordList);
        });
    }
    
    /**
     * 根据渠道和渠道用户id查询最新进件记录
     *
     * @param channel 渠道
     * @param cuid     渠道用户id
     * @return 进件记录
     */
    public CreditApplyRecord findLatestByChannelAndCuidAndCreditStatus(String channel, String cuid, CreditApplyStatus creditStatus) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getCuid, cuid)
                    .andEqual(CreditApplyRecord::getCreditStatus, creditStatus);
            List<CreditApplyRecord> creditApplyRecordList = creditApplyRecordMapper
            		.findAllByConditionHints(condition, new Hints<CreditApplyRecord>()
            				.addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(creditApplyRecordList);
        });
    }


    /**
     * 根据渠道和请求流水号查询进件记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求流水号
     * @return 进件记录
     */
    public CreditApplyRecord findByChannelAndRequestSerialWithoutNull(String channel, String requestSerial) {
        return super.apply(() -> {
            final CreditApplyRecord creditApplyRecord = this.findByChannelAndRequestSerial(channel, requestSerial);
            ValidateUtil.checkArgument(creditApplyRecord != null, "查询进件记录异常");
            return creditApplyRecord;
        });
    }

    /**
     * 根据渠道和请求流水号查询进件记录
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return 进件记录
     */
    public List<CreditApplyRecord> findAcceptedByChannelAndUid(String channel, String uid) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andEqual(CreditApplyRecord::getUid, uid)
                    .andEqual(CreditApplyRecord::getCreditStatus, CreditApplyStatus.ACCEPTED)
            ;
            return creditApplyRecordMapper.findAllByConditionHints(condition, new Hints<CreditApplyRecord>().addSort(CreditApplyRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 分区分页查询待提交授信记录
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @return List<CreditApplyRecord>
     */
    public List<CreditApplyRecord> findPreProcessingRecord(Integer shardingTotal, Integer shardingItem, Integer limit) {
        return super.apply(() -> creditApplyRecordMapper.findPreProcessingRecord(shardingTotal, shardingItem, limit));
    }

    /**
     * 批量保存
     * @param creditApplyRecordList 授信申请记录
     */
    public void batchSave(List<CreditApplyRecord> creditApplyRecordList) {
        if (CollectionUtils.isEmpty(creditApplyRecordList)) {
            return;
        }
        super.apply(() -> {
            creditApplyRecordList.forEach(creditApplyRecord -> {
                if (creditApplyRecord.getCreatedAt() == null) {
                    creditApplyRecord.setCreatedAt(LocalDateTime.now());
                }
                if (creditApplyRecord.getUpdatedAt() == null) {
                    creditApplyRecord.setUpdatedAt(LocalDateTime.now());
                }
                creditApplyRecord.setMessage(StringUtils.substring(creditApplyRecord.getMessage(), 0, 2000));
            });
            creditApplyRecordMapper.saveAllByHints(creditApplyRecordList, new Hints<CreditApplyRecord>().ignoreNullValue(false));
        });
    }

    /**
     * 数据不存在时，保存
     *
     * @param creditApplyRecord 授信申请记录
     */
    public void saveIfAbsent(CreditApplyRecord creditApplyRecord) {
        super.apply(() -> {
            CreditApplyRecord existedCreditApplyRecord = findByChannelAndRequestSerial(creditApplyRecord.getChannel(), creditApplyRecord.getRequestSerial());
            if (existedCreditApplyRecord != null) {
                return;
            }
            if (creditApplyRecord.getCreatedAt() == null) {
                creditApplyRecord.setCreatedAt(LocalDateTime.now());
            }
            if (creditApplyRecord.getUpdatedAt() == null) {
                creditApplyRecord.setUpdatedAt(LocalDateTime.now());
            }
            creditApplyRecord.setMessage(StringUtils.substring(creditApplyRecord.getMessage(), 0, 2000));
            creditApplyRecordMapper.save(creditApplyRecord);
        });
    }

    /**
     * 根据渠道和授信开始时间查询授信成功记录
     *
     * @param channel 渠道
     * @param beginTime 授信开始时间
     * @param endTime 授信结束时间
     * @return List<CreditApplyRecord>
     */
    public List<CreditApplyRecord> findCreditSuccessByChannelAndCreditTime(String channel, Date beginTime, Date endTime) {
        return apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andBetween(CreditApplyRecord::getCreatedAt, beginTime, endTime)
                    .andEqual(CreditApplyRecord::getCreditStatus, CreditApplyStatus.ACCEPTED)
            ;
            return creditApplyRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 根据渠道和账户号查询进件记录
     *
     * @param channel              渠道
     * @param channelAccountIdList 渠道账户号
     * @return 进件记录
     */
    public List<CreditApplyRecord> findByChannelAndAccount(String channel, List<String> channelAccountIdList) {
        return super.apply(() -> {
            Condition<CreditApplyRecord> condition = new Condition<>(CreditApplyRecord.class);
            condition.and()
                    .andEqual(CreditApplyRecord::getChannel, channel)
                    .andIn(CreditApplyRecord::getChannelAccountId, channelAccountIdList)
            ;
            return creditApplyRecordMapper.findAllByCondition(condition);
        });
    }
}
