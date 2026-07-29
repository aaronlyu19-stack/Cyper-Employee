package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.repository.LendTrialRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款试算纪录相关操作
 *
 * @author liuchenglong
 * @date 2025-02-25 17:56
 */
@Service("apiLendTrialRecordService")
public class LendTrialRecordService {

    @Autowired
    private LendTrialRecordRepository lendTrialRecordRepository;


    /**
     * 保存借款试算记录
     *
     * @param lendTrialApplyBO  借款试算请求
     * @param lendTrialResultBO 借款试算结果
     */
    public void saveLendTrialRecord(LendTrialApplyBO lendTrialApplyBO, LendTrialResultBO lendTrialResultBO) {
        LendTrialRecord lendTrialRecordBO = LendMapping.INSTANCE.convertToLendTrailRecord(lendTrialApplyBO, lendTrialResultBO);
        lendTrialRecordRepository.save(lendTrialRecordBO);
    }

    /**
     * 查询最近一条试算记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return LendTrialRecord
     */
    public LendTrialRecord findLastByChannelAndUid(String channel, String uid) {
        return lendTrialRecordRepository.findLastByChannelAndUid(channel, uid, LendTrialStatus.SUCCESS, null);
    }

    /**
     * 查询试算记录
     *
     * @param channelLendTrialSerial 试算流水号
     * @param channel                渠道
     * @return LendTrialRecord
     */
    public LendTrialRecord findRecordByTrialSerial(String channelLendTrialSerial, String channel) {
        return lendTrialRecordRepository.findRecordByTrialSerial(channelLendTrialSerial, channel);
    }

}
