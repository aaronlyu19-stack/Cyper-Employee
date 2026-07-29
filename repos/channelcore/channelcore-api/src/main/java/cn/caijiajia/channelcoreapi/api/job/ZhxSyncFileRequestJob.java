package cn.caijiajia.channelcoreapi.api.job;



import cn.caijiajia.channelcoreapi.common.file.bean.FileHandleStatus;
import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.common.file.FileSyncService;
import cn.caijiajia.channelcoreapi.repository.FileSyncRepo;
import cn.caijiajia.channelcoreapi.repository.po.FileSyncRequest;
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
@JobInfo(jobName = "zhxSncFileRequestJob")
public class ZhxSyncFileRequestJob extends BaseJob<FileSyncRequest> {

    @Autowired
    private FileSyncRepo fileSyncRepo;

    @Autowired
    private FileSyncService fileSyncService;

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
        int retryLimit = Optional.ofNullable(externalData).map(JSON::parseObject).map(e -> e.getInteger("retryLimit")).orElse(0);
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit)
                .handleStatus(FileHandleStatus.INIT.name())
                .retryLimit(retryLimit).build();
        return fileSyncRepo.queryHandleData(jobCommonBo);
    }

    @Override
    protected String distributedLockKey(FileSyncRequest fileSyncRequest) {
        return "channelcore:or:syncFileRequestJob:" + fileSyncRequest.getBizSerial();
    }

    /**
     * 处理
     * @param fileSyncRequest 文件请求
     */
    @Override
    public void process(FileSyncRequest fileSyncRequest) {log.info("开始处理syncFileRequestJob, serial{}", fileSyncRequest.getBizSerial());
        FileSyncBO fileSyncBO = convertToBo(fileSyncRequest.getFileInfo());
        if (fileSyncBO != null) {
            fileSyncService.handleSyncFile(fileSyncBO);
            log.info("处理结束, fileSyncRequest{}", fileSyncRequest.getBizSerial());
        }
    }

    private FileSyncBO convertToBo(String fileInfo) {
        return Optional.ofNullable(fileInfo)
                .map(e -> JSON.parseObject(e, FileSyncBO.class))
                .orElse(null);
    }
}
