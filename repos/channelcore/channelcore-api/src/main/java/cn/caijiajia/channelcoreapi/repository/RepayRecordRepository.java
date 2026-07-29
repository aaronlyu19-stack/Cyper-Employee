package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.repository.mapper.RepayRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款记录
 *
 * @author wuqingwu
 * @date 2025/02/13 19:04
 */
@Repository
public class RepayRecordRepository extends BaseRepository {

    @Autowired
    private RepayRecordMapper repayRecordMapper;


    /**
     * 根据渠道、渠道流水号查询还款记录
     *
     * @param channelSerial 渠道流水号
     * @param channel       渠道
     * @return 还款记录
     */
    public RepayRecord queryByChannelSerialAndChannel(String channel, String channelSerial) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getChannelRepaySerial, channelSerial);

            List<RepayRecord> repayRecords = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(repayRecords);
        });
    }
    
    /**
     * 根据渠道、渠道流水号查询还款记录
     *
     * @param channelSerial 渠道流水号
     * @param channel       渠道
     * @return 还款记录
     */
    public List<RepayRecord> queryListByChannelSerialAndChannel(String channel, String channelSerial) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getChannelRepaySerial, channelSerial);

            List<RepayRecord> repayRecords = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return repayRecords;
        });
    }

    /**
     * 根据内部还款流水号查询还款记录
     *
     * @param repaySerial 内部还款流水号
     * @return 还款记录
     */
    public RepayRecord queryByChannelAndRepaySerial(String channel, String repaySerial) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getRepaySerial, repaySerial);
            final List<RepayRecord> repayRecordList = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(repayRecordList);
        });
    }
    
    /**
     * 根据内部还款流水号查询还款记录
     *
     * @param channel 渠道
     * @param repaySerial 内部还款流水号
     * @param orderNo 内部订单号
     * @return 还款记录
     */
    public RepayRecord queryByChannelAndRepaySerialAndOrderNo(String channel, String repaySerial, String orderNo) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getRepaySerial, repaySerial)
                    .andEqual(RepayRecord::getOrderNo, orderNo);
            final List<RepayRecord> repayRecordList = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(repayRecordList);
        });
    }
    
    /**
     * 根据内部还款流水号查询还款记录
     * @param channel
     * @param repaySerial
     * @return
     */
    public List<RepayRecord> queryBychannelAndRepaySerialList(String channel, String repaySerial){
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getRepaySerial, repaySerial);
            final List<RepayRecord> repayRecordList = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return repayRecordList;
        });
    }

    /**
     * 根据渠道、还款通知流水号查询还款记录
     *
     * @param repayNotifySerial 还款通知流水号
     * @param channel           渠道
     * @return 还款记录
     */
    public RepayRecord queryByRepayNotifySerialAndChannel(String channel, String repayNotifySerial) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getRepayNotifySerial, repayNotifySerial);

            Hints<RepayRecord> hints = new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC);
            List<RepayRecord> repayRecords = repayRecordMapper.findAllByConditionHints(condition, hints);
            return super.findFirst(repayRecords);
        });
    }

    /**
     * 根据内部还款流水号查询还款记录
     *
     * @param repaySerial 内部还款流水号
     * @return 还款记录
     */
    public List<RepayRecord> queryListByRepaySerial(String repaySerial) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getRepaySerial, repaySerial);
            return repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 保存还款记录
     *
     * @param repayRecord 还款对象
     */
    public void save(RepayRecord repayRecord) {
        super.apply(() -> {
            repayRecord.setMessage(StringUtils.substring(repayRecord.getMessage(), 0, 2000));
            repayRecord.setCreatedAt(LocalDateTime.now());
            repayRecord.setUpdatedAt(LocalDateTime.now());
            final int i = repayRecordMapper.save(repayRecord);
            ValidateUtil.checkArgument(i == 1, "保存还款记录失败");
        });
    }

    /**
     * 批量 保存
     *
     * @param repayRecordList 还款记录列表
     */
    public void batchSave(List<RepayRecord> repayRecordList) {
        super.apply(() -> {
            repayRecordList.forEach(repayRecord -> {
                repayRecord.setMessage(StringUtils.substring(repayRecord.getMessage(), 0, 2000));
                if (repayRecord.getCreatedAt() == null) {
                    repayRecord.setCreatedAt(LocalDateTime.now());
                }
                if (repayRecord.getUpdatedAt() == null) {
                    repayRecord.setUpdatedAt(LocalDateTime.now());
                }
            });
            repayRecordMapper.saveAllByHints(repayRecordList, new Hints<RepayRecord>().ignoreNullValue(false));
        });
    }

    /**
     * 根据流水号更新还款记录对象
     *
     * @param repayRecord 还款记录
     */
    public void update(RepayRecord repayRecord) {
        super.apply(() -> {
            repayRecord.setMessage(StringUtils.substring(repayRecord.getMessage(), 0, 2000));
            repayRecord.setUpdatedAt(LocalDateTime.now());
            final int row = repayRecordMapper.updateByPrimaryKey(repayRecord);
            ValidateUtil.checkArgument(row > 0, "更新还款记录失败");
        });
    }


    /**
     * 根据渠道、渠道订单号查询还款记录
     *
     * @param channelLoanId 渠道订单号
     * @param channel       渠道
     * @return 还款记录
     */
    public List<RepayRecord> queryByChannelLoanIdAndChannel(String channel, String channelLoanId) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getChannelLoanId, channelLoanId);

            return repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 更新还款通知流水号
     *
     * @param id                主键ID
     * @param repayNotifySerial 还款通知流水号
     */
    public void updateRepayNotifySerial(Long id, String repayNotifySerial) {
        super.apply(() -> {
            RepayRecord updateRecord = new RepayRecord();
            updateRecord.setId(id);
            updateRecord.setRepayNotifySerial(repayNotifySerial);
            repayRecordMapper.updateByPrimaryKey(updateRecord);
        });
    }

    /**
     * 查询还款记录列表
     *
     * @param channel       渠道
     * @param limit         条数
     * @param shardingTotal 分片总数
     * @param shardingItem  分片序号
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param repayStatus   还款状态
     * @return 还款记录
     */
    public List<RepayRecord> queryRepayRecordList(String channel, Integer limit, Integer shardingTotal, Integer shardingItem,
                                                  LocalDateTime startTime, LocalDateTime endTime, RepayStatusEnum repayStatus) {
        return apply(() -> repayRecordMapper.findRepayRecordList(shardingTotal,
                shardingItem,
                channel,
                repayStatus.name(),
                startTime,
                endTime,
                limit));
    }

    /**
     * 数据不存在时，保存
     *
     * @param repayRecord 还款记录
     */
    public void saveIfAbsent(RepayRecord repayRecord) {
        super.apply(() -> {
            RepayRecord existedRepayRecord = queryByChannelSerialAndChannel(repayRecord.getChannel(), repayRecord.getChannelRepaySerial());
            if (existedRepayRecord != null) {
                return;
            }
            if (repayRecord.getCreatedAt() == null) {
                repayRecord.setCreatedAt(LocalDateTime.now());
            }
            if (repayRecord.getUpdatedAt() == null) {
                repayRecord.setUpdatedAt(LocalDateTime.now());
            }
            repayRecord.setMessage(StringUtils.substring(repayRecord.getMessage(), 0, 2000));
            repayRecordMapper.save(repayRecord);
        });
    }


    /**
     * 根据渠道和还款流水号列表查询还款记录
     *
     * @param channel                渠道
     * @param channelRepaySerialList 还款流水号列表
     * @return 还款记录列表
     */
    public List<RepayRecord> queryListByRepaySerialAndChannel(String channel, List<String> channelRepaySerialList) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andIn(RepayRecord::getChannelRepaySerial, channelRepaySerialList);
            return repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 根据渠道、渠道流水号、订单号查询还款记录
     *
     * @param channelSerial 渠道流水号
     * @param channel       渠道
     * @return 还款记录
     */
    public List<RepayRecord> queryListByChannelSerialAndChannelAndOrderNo(String channel, String channelSerial, String orderNo) {
        return super.apply(() -> {
            Condition<RepayRecord> condition = new Condition<>(RepayRecord.class);
            condition.and()
                    .andEqual(RepayRecord::getChannel, channel)
                    .andEqual(RepayRecord::getChannelRepaySerial, channelSerial)
                    .andEqual(RepayRecord::getOrderNo, orderNo);

            List<RepayRecord> repayRecords = repayRecordMapper.findAllByConditionHints(condition, new Hints<RepayRecord>().addSort(RepayRecord::getUpdatedAt, Direction.DESC));
            return repayRecords;
        });
    }
}
