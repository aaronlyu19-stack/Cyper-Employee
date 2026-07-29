package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.repository.mapper.RepayTrialRecordMapper;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.po.RepayTrialRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * 还款试算记录
 *
 * @author: wuqingwu
 * @create: 2025/02/13 19:06
 */
@Repository
public class RepayTrialRecordRepository extends BaseRepository {

    @Autowired
    private RepayTrialRecordMapper repayTrialRecordMapper;


    /**
     * 根据渠道、渠道流水号查询还款试算记录
     * @param channelSerial 渠道流水号
     * @param channel 渠道
     * @return 还款试算记录
     */
    public RepayTrialRecordBO queryByChannelSerialAndChannel(String channelSerial, String channel){
        return super.apply(() -> {
            Condition<RepayTrialRecord> condition = new Condition<>(RepayTrialRecord.class);
            condition.and()
                    .andEqual(RepayTrialRecord::getChannel, channel)
                    .andEqual(RepayTrialRecord::getChannelRepayTrialSerial, channelSerial)
            ;
            RepayTrialRecord repayTrialRecord = repayTrialRecordMapper.findSingle(condition);
            return RepayMapping.INSTANCE.convertRepayTrialRecordBO(repayTrialRecord);
        });
    }

    /**
     * 保存还款试算记录
     * @param repayTrialRecordBO 还款对象
     */
    public void save(RepayTrialRecordBO repayTrialRecordBO) {
        super.apply(() -> {
            repayTrialRecordBO.setCreatedAt(LocalDateTime.now());
            repayTrialRecordBO.setUpdatedAt(LocalDateTime.now());
            RepayTrialRecord repayTrialRecord = RepayMapping.INSTANCE.convertRepayTrialRecord(repayTrialRecordBO);
            final int i = repayTrialRecordMapper.saveByHints(repayTrialRecord,new Hints<RepayRecordBO>().ignoreNullValue(true));
            ValidateUtil.checkArgument(i == 1, "保存还款试算记录失败");
        });
    }
}
