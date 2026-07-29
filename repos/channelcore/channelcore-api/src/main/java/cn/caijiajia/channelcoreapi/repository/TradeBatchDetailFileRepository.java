package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.ApiTradeBatchDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 文件批处理详情存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class TradeBatchDetailFileRepository extends BaseRepository {

    @Autowired
    private ApiTradeBatchDetailFileMapper apiTradeBatchDetailFileMapper;

    /**
     * 保存文件批处理详情记录
     *
     * @param tradeBatchDetailFile 文件批处理详情记录
     */
    public TradeBatchDetailFile save(TradeBatchDetailFile tradeBatchDetailFile) {
        return super.apply(() -> {
            tradeBatchDetailFile.setCreatedAt(LocalDateTime.now());
            tradeBatchDetailFile.setUpdatedAt(LocalDateTime.now());
            final int i = apiTradeBatchDetailFileMapper.save(tradeBatchDetailFile);
            ValidateUtil.checkArgument(i == 1, "保存文件批处理详情记录失败");
            return tradeBatchDetailFile;
        });
    }

    /**
     * 更新文件批处理详情记录
     *
     * @param tradeBatchDetailFile 文件批处理详情记录
     */
    public void update(TradeBatchDetailFile tradeBatchDetailFile) {
        super.apply(() -> {
            tradeBatchDetailFile.setUpdatedAt(LocalDateTime.now());
            final int row = apiTradeBatchDetailFileMapper.updateByPrimaryKey(tradeBatchDetailFile);
            ValidateUtil.checkArgument(row > 0, "更新文件批处理详情记录失败");
        });
    }

    /**
     * 查询文件批处理详情记录
     *
     * @param channel   渠道
     * @param batchUuid 批次业务uuid
     * @return 文件批处理详情记录
     */
    public List<TradeBatchDetailFile> findListByChannelAndUuid(String channel, String batchUuid) {
        return super.apply(() -> {
            Condition<TradeBatchDetailFile> condition = new Condition<>(TradeBatchDetailFile.class);
            condition.and()
                    .andEqual(TradeBatchDetailFile::getChannel, channel)
                    .andEqual(TradeBatchDetailFile::getBatchUuid, batchUuid)
            ;
            return apiTradeBatchDetailFileMapper.findAllByCondition(condition);
        });
    }
    
    /**
     * 查询文件批处理详情记录
     * @param channel 渠道
     * @param batchUuid 批次业务uuid
     * @param batchNo 批次|分片
     * @return
     */
    public List<TradeBatchDetailFile> findListByChannelAndUuidAndBatchNo(String channel, String batchUuid, String batchNo) {
        return super.apply(() -> {
            Condition<TradeBatchDetailFile> condition = new Condition<>(TradeBatchDetailFile.class);
            condition.and()
                    .andEqual(TradeBatchDetailFile::getChannel, channel)
                    .andEqual(TradeBatchDetailFile::getBatchUuid, batchUuid)
                    .andEqual(TradeBatchDetailFile::getBatchNo, batchNo)
            ;
            return apiTradeBatchDetailFileMapper.findAllByCondition(condition);
        });
    }

}
