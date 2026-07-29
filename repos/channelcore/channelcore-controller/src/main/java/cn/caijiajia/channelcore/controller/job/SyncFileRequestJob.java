package cn.caijiajia.channelcore.controller.job;


import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.service.file.FileConverter;
import cn.caijiajia.channelcore.components.service.file.FileSyncServiceFactory;
import cn.caijiajia.channelcore.components.service.file.IFileSyncService;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.FileSyncRequest;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * ares批量接口处理
 * @author xiayu
 */
@Slf4j
@JobInfo(jobName = "syncFileRequestJob")
public class SyncFileRequestJob extends BaseJob<FileSyncRequest> {

    @Autowired
    private FileSyncRepo fileSyncRepo;

    @Autowired
    private FileConverter fileConverter;

    @Autowired
    private FileSyncServiceFactory fileSyncServiceFactory;

    /**
     * 查询需要处理的数据
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @param externalData
     * @return 要处理的批次号
     */
    @Override
    public List<FileSyncRequest> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        String entryScene = Optional.ofNullable(externalData).map(JSON::parseObject).map(e -> e.getString("entryScene")).orElse(null);
        int retryLimit = Optional.ofNullable(externalData).map(JSON::parseObject).map(e -> e.getInteger("retryLimit")).orElse(0);
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit)
                .scene(entryScene)
                .handleStatus(FileHandleStatus.INIT.name())
                .retryLimit(retryLimit).build();
        return fileSyncRepo.queryHandleData(jobCommonBo);
    }

    @Override
    protected String distributedLockKey(FileSyncRequest fileSyncRequest) {
        return "xdchannelcore:or:syncFileRequestJob:" + fileSyncRequest.getBizSerial();
    }

    /**
     * 处理
     * @param fileSyncRequest 文件请求
     */
    @Override
    public void process(FileSyncRequest fileSyncRequest) {log.info("开始处理syncFileRequestJob, serial{}", fileSyncRequest.getBizSerial());
        FileSyncBO fileSyncBO = fileConverter.convertToBo(fileSyncRequest);
        IFileSyncService iFileSyncService = fileSyncServiceFactory.fetchFixService(fileSyncBO.getScene().name());
        if (iFileSyncService != null) {
            iFileSyncService.execute(fileSyncBO);
        }
        log.info("处理结束, fileSyncRequest{}", fileSyncRequest.getBizSerial());
    }


}
