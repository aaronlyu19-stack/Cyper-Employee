package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.LendRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 借款记录Repository
 *
 * @author liuchenglong
 * @date 2025-02-20 15:16
 */
@Repository
@RequiredArgsConstructor
public class LendRecordRepository extends BaseRepository {

    private static final String HB_CHANNEL = "SHHB";

    private final LendRecordMapper lendRecordMapper;

    /**
     * 查询用户首借订单
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 借款记录
     */
    public LendRecord queryFirstByChannelAndUid(String channel, String uid) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getChannel, channel)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("created_at", Direction.ASC));
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 查询用户最新订单
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 借款记录
     */
    public LendRecord queryLastByChannelAndUid(String channel, String uid) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getChannel, channel)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS)
                    .andIsNotNull(LendRecord::getLentTime);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>()
                            .addSort("lent_time", Direction.DESC)
                            .limit(1));
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 查询用户最新订单
     *
     * @param uid     用户id
     * @return 借款记录
     */
    public LendRecord queryRdLastByUid(String uid) {
        ValidateUtil.checkArgument(StringUtils.isNotBlank(uid), "uid不能为空");
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getUid, uid)
                    .andNotEqual(LendRecord::getChannel, HB_CHANNEL)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS)
                    .andIsNotNull(LendRecord::getLentTime);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>()
                            .addSort("lent_time", Direction.DESC)
                            .limit(1));
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 查询最新借款终态订单
     *
     * @param channel
     * @param uid
     * @return
     */
    public LendRecord queryLatestByChannelAndUid(String channel, String uid) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getChannel, channel);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("updated_at", Direction.DESC));
            if (!lendRecordList.isEmpty()) {
                lendRecordList = lendRecordList.stream().filter(record ->
                        LendStatus.isTerminalStatus(record.getLoanStatus())).collect(Collectors.toList());
            }
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 根据渠道+UID+审核状态查询最新的订单
     *
     * @param channel
     * @param uid
     * @param auditStatus
     * @return
     */
    public LendRecord queryLatestByChannelAndUidAndAuditStatus(String channel, String uid, AuditStatus auditStatus) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getChannel, channel)
                    .andEqual(LendRecord::getAuditStatus, auditStatus);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("updated_at", Direction.DESC));
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 根据渠道流水号和渠道查询借款记录
     *
     * @param channelLendSerial 渠道借款流水号
     * @param channel           渠道
     * @return 借款记录
     */
    public LendRecord queryByChannelSerialAndChannel(String channelLendSerial, String channel) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and().andEqual(LendRecord::getChannelLendSerial, channelLendSerial)
                    .andEqual(LendRecord::getChannel, channel);
            List<LendRecord> lendRecordList = lendRecordMapper.findAllByConditionHints(condition,
                    new Hints<>().addSort("created_at", Direction.DESC));
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 根据渠道订单号和渠道查询借款记录
     *
     * @param channelLoanId 渠道订单号
     * @param channel       渠道
     * @return 借款记录
     */
    public LendRecord queryByChannelLoanIdAndChannel(String channelLoanId, String channel) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and().andEqual(LendRecord::getChannelLoanId, channelLoanId)
                    .andEqual(LendRecord::getChannel, channel);
            final List<LendRecord> lendRecordList = lendRecordMapper.findAllByCondition(condition);
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 批量根据渠道订单号和渠道查询借款记录
     * 用于优化 N+1 查询问题
     *
     * @param channelLoanIds 渠道订单号列表
     * @param channel        渠道
     * @return 借款记录列表
     */
    public List<LendRecord> queryByChannelLoanIdsAndChannel(List<String> channelLoanIds, String channel) {
        if (CollectionUtils.isEmpty(channelLoanIds)) {
            return Lists.newArrayList();
        }
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andIn(LendRecord::getChannelLoanId, channelLoanIds)
                    .andEqual(LendRecord::getChannel, channel);
            return lendRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 根据借款流水号查询借款记录
     *
     * @param channel    渠道
     * @param lendSerial 借款流水号
     * @return 借款记录
     */
    public LendRecord queryByLendSerial(String channel, String lendSerial) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getLendSerial, lendSerial)
                    .andEqual(LendRecord::getChannel, channel);
            final List<LendRecord> lendRecordList = lendRecordMapper.findAllByCondition(condition);
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 根据借款流水号查询借款记录
     *
     * @param lendSerial 借款流水号
     * @return 借款记录
     */
    public LendRecord queryByLendSerial(String lendSerial) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and().andEqual(LendRecord::getLendSerial, lendSerial);
            final List<LendRecord> lendRecordList = lendRecordMapper.findAllByCondition(condition);
            return super.findFirst(lendRecordList);
        });
    }

    /**
     * 保存借款记录
     *
     * @param lendRecord 借款记录
     */
    public void save(LendRecord lendRecord) {
        apply(() -> {
            lendRecord.setMessage(StringUtils.substring(lendRecord.getMessage(), 0, 2000));
            lendRecord.setCreatedAt(LocalDateTime.now());
            lendRecord.setUpdatedAt(LocalDateTime.now());
            int num = lendRecordMapper.save(lendRecord);
            ValidateUtil.checkArgument(num == 1, "保存借款记录失败");
        });
    }

    /**
     * 根据借款流水号，更新借款记录
     *
     * @param lendRecord 借款记录
     */
    public void updateByLendSerial(LendRecord lendRecord) {
        apply(() -> {
            lendRecord.setMessage(StringUtils.substring(lendRecord.getMessage(), 0, 2000));
            lendRecord.setUpdatedAt(LocalDateTime.now());
            final int row = lendRecordMapper.updateByPrimaryKey(lendRecord);
            ValidateUtil.checkArgument(row > 0, "更新借款记录失败");
        });
    }

    /**
     * 查询用户轻资产在贷所有订单
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 订单列表
     */
    public List<LendRecord> findLightLendingLendRecordByChannelAndUid(String channel, String uid) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and().andEqual(LendRecord::getChannel, channel)
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS).andEqual(LendRecord::getBusinessType, ApiBusinessTypeEnum.API_LIGHT.name());
            return lendRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 查询渠道放款成功所有订单
     *
     * @param channel   渠道
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @return 所有订单
     */
    public List<LendRecord> findLoanSuccessByChannelAndLendTime(String channel, Date beginTime, Date endTime) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getChannel, channel)
                    .andBetween(LendRecord::getLendTime, beginTime, endTime)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS)
            ;
            return lendRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 根据订单号查询借款记录
     *
     * @param channel  渠道
     * @param orderNos 订单号列表
     * @return 借款记录
     */
    public List<LendRecord> queryByOrderNos(String channel, List<String> orderNos) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and().andIn(LendRecord::getOrderNo, orderNos);
            if (StringUtils.isNotBlank(channel)) {
                condition.and().andEqual(LendRecord::getChannel, channel);
            }
            return lendRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 查询放款成功的订单
     *
     * @param uid      uid
     * @param channel  渠道
     * @param orderNos 内部订单号
     * @return 借款记录
     */
    public List<LendRecord> findLoanSuccessByuidAndChannel(String uid, String channel, List<String> orderNos) {
        return apply(() -> {
            Condition<LendRecord> condition = new Condition<>(LendRecord.class);
            condition.and()
                    .andEqual(LendRecord::getChannel, channel)
                    .andEqual(LendRecord::getUid, uid)
                    .andEqual(LendRecord::getLoanStatus, LendStatus.SUCCESS);
            if (CollectionUtils.isNotEmpty(orderNos)) {
                condition.and().andIn(LendRecord::getOrderNo, orderNos);
            }
            return lendRecordMapper.findAllByCondition(condition);
        });
    }

    /**
     * 查询借款记录列表
     *
     * @param channel       渠道
     * @param limit         条数
     * @param shardingTotal 总分片
     * @param shardingItem  当前分片
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param lendStatus    借款状态
     * @return 借款记录
     */
    public List<LendRecord> queryLendRecordList(String channel, Integer limit, Integer shardingTotal, Integer shardingItem,
                                                LocalDateTime startTime, LocalDateTime endTime, LendStatus lendStatus) {
        return apply(() -> lendRecordMapper.findLendRecordList(shardingTotal,
                shardingItem,
                channel,
                lendStatus.name(),
                startTime,
                endTime,
                limit));
    }

    /**
     * 批量保存
     *
     * @param lendRecordList 借款记录
     */
    public void batchSave(List<LendRecord> lendRecordList) {
        if (CollectionUtils.isEmpty(lendRecordList)) {
            return;
        }
        apply(() -> {
            lendRecordList.forEach(lendRecord -> {
                lendRecord.setMessage(StringUtils.substring(lendRecord.getMessage(), 0, 2000));
                if (lendRecord.getCreatedAt() == null) {
                    lendRecord.setCreatedAt(LocalDateTime.now());
                }
                if (lendRecord.getUpdatedAt() == null) {
                    lendRecord.setUpdatedAt(LocalDateTime.now());
                }
            });
            lendRecordMapper.saveAllByHints(lendRecordList, new Hints<LendRecord>().ignoreNullValue(false));
        });
    }

    /**
     * 数据不存在时，保存
     *
     * @param lendRecord 借款记录
     */
    public void saveIfAbsent(LendRecord lendRecord) {
        super.apply(() -> {
            LendRecord existLendRecord = queryByChannelSerialAndChannel(lendRecord.getChannelLendSerial(), lendRecord.getChannel());
            if (existLendRecord != null) {
                return;
            }
            lendRecord.setMessage(StringUtils.substring(lendRecord.getMessage(), 0, 2000));
            if (lendRecord.getCreatedAt() == null) {
                lendRecord.setCreatedAt(LocalDateTime.now());
            }
            if (lendRecord.getUpdatedAt() == null) {
                lendRecord.setUpdatedAt(LocalDateTime.now());
            }
            lendRecordMapper.save(lendRecord);
        });
    }
}
