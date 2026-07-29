package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.convertor.SettleCertMapping;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.repository.mapper.SettleCertRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.SettleCertRecord;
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
 * 结清证明申请记录存储
 *
 * @author liuchenglong
 * @date 2025-09-01 15:48
 */
@Repository
public class SettleCertRecordRepository extends BaseRepository {

    @Autowired
    private SettleCertRecordMapper settleCertRecordMapper;

    /**
     * 根据渠道和请求流水查询
     *
     * @param channel       渠道
     * @param requestSerial 请求流水
     * @return 结清证明申请记录
     */
    public SettleCertRecord findByChannelAndRequestSerial(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<SettleCertRecord> condition = new Condition<>(SettleCertRecord.class);
            condition.and()
                    .andEqual(SettleCertRecord::getChannel, channel)
                    .andEqual(SettleCertRecord::getRequestSerial, requestSerial);
            final List<SettleCertRecord> settleCertRecordList = settleCertRecordMapper.findAllByConditionHints(condition,
                    new Hints<SettleCertRecord>().addSort(SettleCertRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(settleCertRecordList);
        });
    }

    /**
     * 根据渠道和渠道订单号查询
     *
     * @param channel       渠道
     * @param channelLoanId 渠道订单号
     * @return 结清证明申请记录
     */
    public SettleCertRecord findByChannelAndChannelLoanId(String channel, String channelLoanId) {
        return super.apply(() -> {
            Condition<SettleCertRecord> condition = new Condition<>(SettleCertRecord.class);
            condition.and()
                    .andEqual(SettleCertRecord::getChannel, channel)
                    .andEqual(SettleCertRecord::getChannelLoanId, channelLoanId);
            final List<SettleCertRecord> settleCertRecordList = settleCertRecordMapper.findAllByConditionHints(condition,
                    new Hints<SettleCertRecord>().addSort(SettleCertRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(settleCertRecordList);
        });
    }

    /**
     * 根据渠道参数查询
     *
     * @param channel       渠道
     * @param requestSerial 请求流水
     * @param channelLoanId 渠道订单号
     * @return 结清证明申请记录
     */
    public SettleCertRecord findByChannelParams(String channel, String requestSerial, String channelLoanId) {
        SettleCertRecord settleCertRecord = null;
        if (StringUtils.isNotBlank(requestSerial)) {
            settleCertRecord = this.findByChannelAndRequestSerial(channel, requestSerial);
        }
        if (settleCertRecord == null && StringUtils.isNotBlank(channelLoanId)) {
            settleCertRecord = this.findByChannelAndChannelLoanId(channel, channelLoanId);
        }
        return settleCertRecord;
    }

    /**
     * 保存结清证明申请记录
     *
     * @param settleCertRecord 结清证明申请记录
     */
    public void save(SettleCertRecord settleCertRecord) {
        super.apply(() -> {
            if (settleCertRecord.getCreatedAt() == null) {
                settleCertRecord.setCreatedAt(LocalDateTime.now());
            }
            if (settleCertRecord.getUpdatedAt() == null) {
                settleCertRecord.setUpdatedAt(LocalDateTime.now());
            }
            final int i = settleCertRecordMapper.save(settleCertRecord);
            ValidateUtil.checkArgument(i == 1, "保存结清证明申请记录失败");
        });
    }

    /**
     * 更新结清证明申请记录
     *
     * @param channel           渠道
     * @param applySerial       申请流水号
     * @param settleCertApplyBO 结清证明申请BO
     */
    public void updateSettleCertRecord(String channel, String applySerial, SettleCertApplyBO settleCertApplyBO) {
        final SettleCertRecord settleCertRecord = this.findByChannelAndRequestSerial(channel, applySerial);
        ValidateUtil.checkArgument(settleCertRecord != null, "settleCertRecord is null");
        SettleCertRecord updateSettleCertRecord = SettleCertMapping.INSTANCE.convertToSettleCertRecord(settleCertApplyBO);
        updateSettleCertRecord.setId(settleCertRecord.getId());
        settleCertRecordMapper.updateByPrimaryKey(updateSettleCertRecord);
    }
}
