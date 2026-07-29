package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.repository.mapper.LoanSyncRecordMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.http.util.Args;
import org.springframework.stereotype.Repository;

/**
 * 功能描述：账务同步记录操作类
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Repository
public class LoanSyncRecordRepo extends BaseRepository<LoanSyncRecord, LoanSyncRecordMapper> {

    /**
     * 根据请求流水号和渠道查询
     *
     * @param requestSerial 请求流水号
     * @param channel       渠道
     * @return 账务同步记录
     */
    public LoanSyncRecord getByRequestSerialAndChannel(String requestSerial, String channel) {
        Args.notBlank(requestSerial, "requestSerial");
        Args.notBlank(channel, "channel");

        Condition<LoanSyncRecord> condition = new Condition<>(LoanSyncRecord.class);
        condition.and()
                .andEqual(LoanSyncRecord::getRequestSerial, requestSerial)
                .andEqual(LoanSyncRecord::getChannel, channel);

        return findOne(condition);
    }

}