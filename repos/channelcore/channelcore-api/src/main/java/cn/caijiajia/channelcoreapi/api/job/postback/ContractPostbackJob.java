package cn.caijiajia.channelcoreapi.api.job.postback;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.file.ContractReconFileService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 协议回传任务
 *
 * @author liuchenglong
 * @date 2025-09-08 16:55
 */
@Slf4j
@JobInfo
public class ContractPostbackJob extends JobExecutor {

    @Autowired
    private LockService lockService;
    @Autowired
    private ContractReconFileService contractReconFileService;
    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;


    /**
     * 执行作业的方法
     * 该方法负责处理外部数据，通过调度器进行批量处理，并返回作业执行结果
     * 1.查询渠道的协议
     * 2.将协议上传至渠道对应文件服务器
     * <p>
     * {
     * "channel":"JDJQ",
     * "batchNo":"20250508",
     * "limit":200,
     * "fileType":"CONTRACT_FILE"
     * }
     * </p>
     *
     * @param externalData 外部传入的数据，包含作业执行所需的参数
     * @return JobResult 作业执行结果，包括状态码和消息
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData, String jobScheduleId) {
        if (Boolean.FALSE.equals(this.getRunningFlag(jobScheduleId))) {
            log.info("ContractPostbackJob cancel job at loop, jobScheduleId:{}", jobScheduleId);
            return new JobResult(JobCodeMessages.CANCEL_CODE, JobCodeMessages.CANCEL_MESSAGE);
        }
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "入参不能为空");
        }
        final ReconFileBO reconFileBO = JSON.parseObject(externalData, ReconFileBO.class);
        if (reconFileBO == null || StringUtils.isBlank(reconFileBO.getChannel()) || reconFileBO.getFileType() == null) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "入参缺失");
        }
        String channel = reconFileBO.getChannel();
        TradeBatchFileType fileType = reconFileBO.getFileType();
        List<TradeBatchFileType> fileTypes = Collections.singletonList(fileType);
        List<TradeBatchFile> processFileTodayList =
                tradeBatchFileRepository.findByChannelAndProcessStatusAndTody(channel, TradeBatchFileTransfer.O, fileTypes, TradeBatchFileStatus.P);
        if (CollectionUtils.isEmpty(processFileTodayList)) {
            log.info("未查询到待处理文件记录！channel:{}, fileType:{}", channel, fileType);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        List<String> superiorNos = processFileTodayList.stream().map(TradeBatchFile::getSuperiorNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(superiorNos)) {
            log.info("未获取到待处理文件批次！channel:{}, fileType:{}", channel, fileType);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 获取并传输协议
        contractReconFileService.obtainAndTransferContract(superiorNos, reconFileBO, shardingContext);

        // 遍历批次，将完成批次文件记录置为成功
        for (TradeBatchFile tradeBatchFile : processFileTodayList) {
            String batchNo = tradeBatchFile.getBatchNo();
            String lockKey = String.format("finishTradeBatchFileTask_%s_%s_%s", channel, fileType, batchNo);
            lockService.lock(lockKey, () -> this.finishTradeBatchFileTask(tradeBatchFile));
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private boolean finishTradeBatchFileTask(TradeBatchFile tradeBatchFile) {
        String channel = tradeBatchFile.getChannel();
        Long id = tradeBatchFile.getId();
        if (id == null) {
            return false;
        }
        TradeBatchFile latestTradeBatchFile = tradeBatchFileRepository.findByPrimaryKey(tradeBatchFile.getId());
        if (latestTradeBatchFile != null && TradeBatchFileStatus.S.equals(latestTradeBatchFile.getProcessStatus())) {
            log.info("文件对账文件已经处理成功，无需再次更新，channel:{}, id:{}, fileType:{}", channel, id, tradeBatchFile.getFileType());
            return true;
        }
        String superiorNo = tradeBatchFile.getSuperiorNo();
        if (StringUtils.isBlank(superiorNo)) {
            return false;
        }
        boolean hasProcessContractDetailFile = contractReconFileService.hasProcessContractDetailFile(channel, superiorNo);
        if (hasProcessContractDetailFile) {
            return false;
        }
        TradeBatchFile updateTradeBatchFile = new TradeBatchFile();
        updateTradeBatchFile.setId(tradeBatchFile.getId());
        updateTradeBatchFile.setProcessStatus(TradeBatchFileStatus.S);
        tradeBatchFileRepository.update(updateTradeBatchFile);
        return true;
    }
}

