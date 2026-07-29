package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.repository.mapper.RiskAccountOperationRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.RiskAccountOperationRecord;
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
 * 操作额度账户记录
 *
 * @author wangtaotao
 * @date 2025/2/18 17:08
 */
@Repository
public class RiskAccountOperationRecordRepository extends BaseRepository {

    @Autowired
    private RiskAccountOperationRecordMapper riskAccountOperationRecordMapper;


    /**
     * 保存操作额度账户记录
     *
     * @param riskAccountOperationRecord 操作额度账户记录
     */
    public void save(RiskAccountOperationRecord riskAccountOperationRecord) {
        super.apply(() -> {
            riskAccountOperationRecord.setMessage(StringUtils.substring(riskAccountOperationRecord.getMessage(), 0, 2000));
            riskAccountOperationRecord.setCreatedAt(LocalDateTime.now());
            riskAccountOperationRecord.setUpdatedAt(LocalDateTime.now());
            final int num = riskAccountOperationRecordMapper.save(riskAccountOperationRecord);
            ValidateUtil.checkArgument(num == 1, "保存操作额度账户记录失败");
        });
    }

    /**
     * 更新操作额度账户记录
     *
     * @param riskAccountOperationRecord 操作额度账户记录
     */
    public void update(RiskAccountOperationRecord riskAccountOperationRecord) {
        super.apply(() -> {
            riskAccountOperationRecord.setMessage(StringUtils.substring(riskAccountOperationRecord.getMessage(), 0, 2000));
            riskAccountOperationRecord.setUpdatedAt(LocalDateTime.now());
            final int row = riskAccountOperationRecordMapper.updateByPrimaryKey(riskAccountOperationRecord);
            ValidateUtil.checkArgument(row > 0, "更新操作额度账户记录失败");
        });
    }

    /**
     * 按渠道和请求流水号查询操作额度账户记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param uid 用户ID
     */
    public List<RiskAccountOperationRecord> findByChannelAndRequestSerial(String channel, String requestSerial, String uid) {
        return super.apply(() -> {
            Condition<RiskAccountOperationRecord> condition = new Condition<>(RiskAccountOperationRecord.class);
            condition.and()
                    .andEqual(RiskAccountOperationRecord::getChannel, channel)
                    .andEqual(RiskAccountOperationRecord::getBizSerial, requestSerial)
                    .andEqual(RiskAccountOperationRecord::getUid, uid)
            ;
            return riskAccountOperationRecordMapper.findAllByConditionHints(condition,
                    new Hints<RiskAccountOperationRecord>().addSort(RiskAccountOperationRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按渠道和请求流水号查询操作额度账户记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     */
    public List<RiskAccountOperationRecord> findByChannelAndRequestSerial(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<RiskAccountOperationRecord> condition = new Condition<>(RiskAccountOperationRecord.class);
            condition.and()
                    .andEqual(RiskAccountOperationRecord::getChannel, channel)
                    .andEqual(RiskAccountOperationRecord::getBizSerial, requestSerial)
            ;
            return riskAccountOperationRecordMapper.findAllByConditionHints(condition,
                    new Hints<RiskAccountOperationRecord>().addSort(RiskAccountOperationRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按渠道和请求流水号查询操作额度账户记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param operationType 操作类型
     * @param uid 用户ID
     */
    public List<RiskAccountOperationRecord> findByChannelAndSerialAndType(String channel, String requestSerial, RiskAccountOperationEnum operationType, String uid) {
        return super.apply(() -> {
            Condition<RiskAccountOperationRecord> condition = new Condition<>(RiskAccountOperationRecord.class);
            condition.and()
                    .andEqual(RiskAccountOperationRecord::getChannel, channel)
                    .andEqual(RiskAccountOperationRecord::getBizSerial, requestSerial)
                    .andEqual(RiskAccountOperationRecord::getOperationType, operationType)
                    .andEqual(RiskAccountOperationRecord::getUid, uid)
            ;
            return riskAccountOperationRecordMapper.findAllByConditionHints(condition,
                    new Hints<RiskAccountOperationRecord>().addSort(RiskAccountOperationRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按渠道和请求流水号查询操作额度账户记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param operationType 操作类型
     * @param uid 用户ID
     */
    public RiskAccountOperationRecord findOneByChannelAndSerialAndType(String channel, String requestSerial, RiskAccountOperationEnum operationType, String uid) {
        return super.apply(() -> {
            Condition<RiskAccountOperationRecord> condition = new Condition<>(RiskAccountOperationRecord.class);
            condition.and()
                    .andEqual(RiskAccountOperationRecord::getChannel, channel)
                    .andEqual(RiskAccountOperationRecord::getBizSerial, requestSerial)
                    .andEqual(RiskAccountOperationRecord::getOperationType, operationType)
            ;
            final List<RiskAccountOperationRecord> riskAccountOperationRecordList = riskAccountOperationRecordMapper.findAllByConditionHints(condition,
                    new Hints<RiskAccountOperationRecord>().addSort(RiskAccountOperationRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(riskAccountOperationRecordList);
        });
    }
}
