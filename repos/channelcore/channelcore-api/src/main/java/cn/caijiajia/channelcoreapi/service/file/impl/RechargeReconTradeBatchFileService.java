package cn.caijiajia.channelcoreapi.service.file.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.IRechargeReconTradeBatchFileService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.service.file.ReconTradeFileActuator;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.Setter;

/**
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
@Setter
public class RechargeReconTradeBatchFileService implements IRechargeReconTradeBatchFileService {
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private List<ReconTradeFileActuator> reconTradeFileActuator;
    @Autowired
    @Qualifier("reconFileSubmitExecutor")
    private ThreadPoolTaskExecutor reconFileSubmitExecutor;
    
    @Override
    public void handleTradeBatchFile(RechargeReconFileBO rechargeRecordFileBO) {
        final List<TradeBatchFile> tradeBatchFileList = reconFileService.addRechargeRecordTradeBatcFileTask(rechargeRecordFileBO);
        if (CollectionUtils.isNotEmpty(tradeBatchFileList)) {
            List<TradeBatchFile> exeList = tradeBatchFileList.stream().filter(tradeBatch -> tradeBatch.getProcessStatus().getOrder() >= 
            TradeBatchFileStatus.INIT.getOrder()).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(exeList)) {
                exeList.stream().forEach(exeObj -> {
                    ThreadUtil.execute(reconFileSubmitExecutor,
                            () -> this.executeRechargeReconTradeBatch(rechargeRecordFileBO, exeObj), exeObj.getFileType().name());
                });
            }
        }
        
    }
    
    /**
     * 执行账务回灌文件任务
     * 1、调用文件网关加工预标准文件
     *     1.1、对文件网关返回的对象校验，文件过大修改文件任务状态
     * 2、预标准文件落表
     * 
     * @param rechargeRecordFileBO 账务回灌文件对账
     * @param tradeBatchFile 文件任务对象
     */
    public void executeRechargeReconTradeBatch(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        ReconTradeFileActuator fileActuator = adapterReconTradeFileActuator(rechargeRecordFileBO, tradeBatchFile);
        // 转预标准文件
        fileActuator.reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);
        // 预标准文件落表
        fileActuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);
    }
    

    @Override
    public void handleTradeBatchFileSharding(RechargeReconFileBO rechargeRecordFileBO) {
        List<TradeBatchFile> tradeBatchFileTodayList = tradeBatchFileRepository
                .findByChannelAndProcessStatusAndTody(rechargeRecordFileBO.getChannel(),rechargeRecordFileBO.getFileTransfer(), rechargeRecordFileBO.getFileType(),
                        TradeBatchFileStatus.GOAL_PROCESSING);
        for (TradeBatchFile tradeBatchFile : tradeBatchFileTodayList) {
            adapterReconTradeFileActuator(rechargeRecordFileBO, tradeBatchFile)
                      .reconTradeBatchSharding(rechargeRecordFileBO, tradeBatchFile);
        }
    }

    @Override
    public void handleTradeBatchFileShardingMerge(RechargeReconFileBO rechargeRecordFileBO) {
        List<TradeBatchFile> tradeBatchFileTodayList = tradeBatchFileRepository
                .findByChannelAndProcessStatusAndTody(rechargeRecordFileBO.getChannel(),rechargeRecordFileBO.getFileTransfer(), rechargeRecordFileBO.getFileType(),
                        TradeBatchFileStatus.GOAL_PROCESSING);
        for (TradeBatchFile tradeBatchFile : tradeBatchFileTodayList) {
            List<TradeBatchDetailFile> detail = tradeBatchDetailFileRepository
                    .findListByChannelAndUuid(tradeBatchFile.getChannel(), tradeBatchFile.getFileUuid()
                    );
            adapterReconTradeFileActuator(rechargeRecordFileBO, tradeBatchFile)
                      .reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detail);
        }
    }
    
    /**
     * 适配执行器对象
     * 
     * @param rechargeRecordFileBO 文件任务BO
     * @param tradeBatchFile 文件任务对象
     * @return 文件执行器
     */
    private ReconTradeFileActuator adapterReconTradeFileActuator(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        Optional<ReconTradeFileActuator> actuatorObj = reconTradeFileActuator
                .stream().filter(actuator -> actuator.getFileType() == tradeBatchFile.getFileType() 
                && actuator.getFileTransfer() == rechargeRecordFileBO.getFileTransfer()
                ).findFirst();
        ValidateUtil.checkArgument(actuatorObj.isPresent(), "文件处理器未定义,请实现ReconTradeFileActuator接口");
        return actuatorObj.get();
    }

}
