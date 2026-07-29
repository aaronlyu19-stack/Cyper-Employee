package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.repository.mapper.ApiTradeBatchFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.hutool.core.date.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 文件批处理存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class TradeBatchFileRepository extends BaseRepository {

    @Autowired
    private ApiTradeBatchFileMapper apiTradeBatchFileMapper;

    /**
     * 根据主键查询
     *
     * @param id 主键
     * @return 文件批处理记录
     */
    public TradeBatchFile findByPrimaryKey(long id) {
        return super.apply(() ->
                apiTradeBatchFileMapper.findByPrimaryKey(id)
        );
    }

    /**
     * 保存文件批处理记录
     *
     * @param tradeBatchFile 文件批处理记录
     */
    public void save(TradeBatchFile tradeBatchFile) {
        super.apply(() -> {
            tradeBatchFile.setCreatedAt(LocalDateTime.now());
            tradeBatchFile.setUpdatedAt(LocalDateTime.now());
            final int i = apiTradeBatchFileMapper.save(tradeBatchFile);
            ValidateUtil.checkArgument(i == 1, "保存文件批处理记录失败");
        });
    }

    /**
     * 更新文件批处理记录
     *
     * @param tradeBatchFile 文件批处理记录
     */
    public void update(TradeBatchFile tradeBatchFile) {
        super.apply(() -> {
            tradeBatchFile.setUpdatedAt(LocalDateTime.now());
            final int row = apiTradeBatchFileMapper.updateByPrimaryKey(tradeBatchFile);
            ValidateUtil.checkArgument(row > 0, "更新文件批处理记录失败");
        });
    }

    /**
     * 查询文件批处理记录
     *
     * @param channel       渠道
     * @param fileType      文件类型
     * @param batchNo       批次
     * @param processStatus 执行状态
     * @return 文件批处理记录
     */
    public List<TradeBatchFile> findByChannelAndTypeAndBatchAndStatus(String channel, TradeBatchFileType fileType, String batchNo, TradeBatchFileStatus processStatus) {
        return super.apply(() -> {
            Condition<TradeBatchFile> condition = new Condition<>(TradeBatchFile.class);
            condition.and()
                    .andEqual(TradeBatchFile::getChannel, channel)
                    .andEqual(TradeBatchFile::getFileType, fileType)
                    .andEqual(TradeBatchFile::getBatchNo, batchNo)
                    .andEqual(TradeBatchFile::getProcessStatus, processStatus)
            ;
            return apiTradeBatchFileMapper.findAllByConditionHints(condition, new Hints<TradeBatchFile>().addSort(TradeBatchFile::getUpdatedAt, Direction.DESC));
        });
    }
    
    /**
     * 查询文件加工任务
     * 
     * @param channel 渠道
     * @param fileType 文件类型
     * @param batchNo 批次号
     * @param transfer 传输类型(回灌|回传)
     *   协议场景下可能有回灌+回传
     * @return List<TradeBatchFile>
     */
    public List<TradeBatchFile> findByChannelAndTypeAndBatch(String channel, TradeBatchFileType fileType, String batchNo, TradeBatchFileTransfer transfer) {
        return super.apply(() -> {
            Condition<TradeBatchFile> condition = new Condition<>(TradeBatchFile.class);
            condition.and()
                    .andEqual(TradeBatchFile::getChannel, channel)
                    .andEqual(TradeBatchFile::getFileType, fileType)
                    .andEqual(TradeBatchFile::getFileTransfer, transfer)
                    .andEqual(TradeBatchFile::getBatchNo, batchNo)
            ;
            return apiTradeBatchFileMapper.findAllByConditionHints(condition, new Hints<TradeBatchFile>().addSort(TradeBatchFile::getUpdatedAt, Direction.DESC));
        });
    }
    
    /**
     * 查询当天文件加工任务
     * 
     * @param channel 渠道
     * @param fileType 文件类型
     * @param transfer 传输类型(回灌|回传)
     *   协议场景下可能有回灌+回传
     *   
     * @return List<TradeBatchFile>
     */
    public List<TradeBatchFile> findByChannelAndTypeAndToday(String channel, TradeBatchFileType fileType, TradeBatchFileTransfer transfer){
        return super.apply(() -> {
            Condition<TradeBatchFile> condition = new Condition<>(TradeBatchFile.class);
            condition.and()
                    .andEqual(TradeBatchFile::getChannel, channel)
                    .andEqual(TradeBatchFile::getFileType, fileType)
                    .andEqual(TradeBatchFile::getFileTransfer, transfer)
                    .andBetween(TradeBatchFile::getCreatedAt, DateUtil.beginOfDay(DateUtil.date()), DateUtil.endOfDay(DateUtil.date()))
            ;
            return apiTradeBatchFileMapper.findAllByConditionHints(condition, new Hints<TradeBatchFile>().addSort(TradeBatchFile::getId, Direction.DESC));
        });
    }

    /**
     * 查询当天文件加工任务
     * 
     * @param channel 渠道
     * @param transfer 文件批处理输入方式
     * @param listFileType 文件类型
     * @param processStatus 文件批处理状态
     * @return List<TradeBatchFile>
     */
    public List<TradeBatchFile> findByChannelAndProcessStatusAndTody(String channel, TradeBatchFileTransfer transfer, List<TradeBatchFileType> listFileType,TradeBatchFileStatus processStatus) {
        return super.apply(() -> {
            Condition<TradeBatchFile> condition = new Condition<>(TradeBatchFile.class);
            condition.and()
                    .andEqual(TradeBatchFile::getChannel, channel)
                    .andEqual(TradeBatchFile::getFileTransfer, transfer)
                    .andEqual(TradeBatchFile::getProcessStatus, processStatus)
                    .andBetween(TradeBatchFile::getCreatedAt, DateUtil.beginOfDay(DateUtil.date()), DateUtil.endOfDay(DateUtil.date()))
                    .andIn(TradeBatchFile::getFileType, listFileType)
            ;
            return apiTradeBatchFileMapper.findAllByConditionHints(condition, new Hints<TradeBatchFile>().addSort(TradeBatchFile::getUpdatedAt, Direction.DESC));
        });
    }

}
