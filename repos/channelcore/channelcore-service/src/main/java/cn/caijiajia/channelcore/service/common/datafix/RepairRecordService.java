package cn.caijiajia.channelcore.service.common.datafix;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;
import cn.caijiajia.channelcore.enums.RepairStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 修复记录服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/26
 */
@Service
public class RepairRecordService {

    @Autowired
    private DataRepairRecordMapper dataRepairRecordMapper;

    /**
     * 保存修复记录
     *
     * @param batchNo 批次
     * @param fixType 修复类型
     * @param uid     用户id
     * @param channel 渠道
     * @param status  修复状态
     * @param desc    描述
     */
    public void saveRepairRecord(String batchNo, String fixType, String uid, String channel, RepairStatusEnum status, String desc) {
        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setBatchNo(batchNo);
        dataRepairRecord.setBizKey(fixType);
        dataRepairRecord.setUid(uid);
        dataRepairRecord.setChannel(channel);
        dataRepairRecord.setDealStatus(status.name());
        dataRepairRecord.setMsg(desc);
        dataRepairRecordMapper.insertSelective(dataRepairRecord);
    }
}
