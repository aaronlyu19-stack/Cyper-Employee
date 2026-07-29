package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.TradeBatchFile;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.mapper.BusTradeBatchFileMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 文件记录
 * @author xiayu
 */
@Repository
public class TradeBatchFileRepo extends BaseRepository<TradeBatchFile, BusTradeBatchFileMapper> {

    public List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNo(String channel, String fileType, String batchNo) {
        Condition<TradeBatchFile> condition = new Condition<>(TradeBatchFile.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(TradeBatchFile::getChannel, channel);
        }
        if (StringUtils.isNotBlank(fileType)) {
            condition.and().andEqual(TradeBatchFile::getFileType, fileType);
        }
        if (StringUtils.isNotBlank(batchNo)) {
            condition.and().andEqual(TradeBatchFile::getBatchNo, batchNo);
        }

        return findAllByCondition(condition);
    }

}
