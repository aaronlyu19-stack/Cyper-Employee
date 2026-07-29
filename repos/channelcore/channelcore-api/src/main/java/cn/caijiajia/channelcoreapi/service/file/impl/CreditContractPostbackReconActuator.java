package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractSubScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.ContractDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapBuilder;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * Copyright (C) 2025/10/13 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/13 14:22
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 授信协议文件处理器
 * @datetime 2025/10/13 14:22
 **/
@Service
public class CreditContractPostbackReconActuator extends AbstractReconTradeFileProceActuator{
    @Autowired
    private CreditApplyRepository creditApplyRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;
    @Autowired
    private ContractDetailFileMapper contractDetailFileMapper;
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Override
    public void reconTradeBatchExecPreNormalPersis(RechargeReconFileBO rechargeRecordFileBO,
                                                   TradeBatchFile tradeBatchFile) {
        if (tradeBatchFile.getFileTransfer() != TradeBatchFileTransfer.O) {
            return ;
        }
        // 回传协议状态等于INIT才执行
        if (TradeBatchFileStatus.INIT != tradeBatchFile.getProcessStatus()) {
            return ;
        }
        // 查询协议记录
        List<CreditApplyRecord> creditApplyRecordList = creditApplyRepository.findCreditSuccessByChannelAndCreditTime(rechargeRecordFileBO.getChannel()
                , DateUtil.date(rechargeRecordFileBO.getStartDate().atZone(ZoneId.systemDefault()).toInstant())
                , DateUtil.date(rechargeRecordFileBO.getEndDate().atZone(ZoneId.systemDefault()).toInstant()));
        List<Object> contractList = new ArrayList<Object>();
        if (CollectionUtils.isNotEmpty(creditApplyRecordList)) {
            IContractDelegator contractDelegator = delegatorFactory.getDelegator(IContractDelegator.class);
            //遍历授信记录
            for (CreditApplyRecord creditApplyRecord : creditApplyRecordList) {
                final List<ContractSubScene> subSceneList = rechargeRecordFileBO.getPostbackContractScene();
                if (CollectionUtils.isEmpty(subSceneList)) {
                    return;
                }
                final List<String> templates = rechargeRecordFileBO.getPostbackContractTemplateCode();
                //遍历协议子场景
                subSceneList.forEach(subSceneL -> {
                    List<ContractRechargeBO> contract = contractDelegator.queryContractCreated(
                            creditApplyRecord.getLawId(),
                            subSceneL.getContractScene().name()
                            ,null);
                    if (CollectionUtils.isEmpty(contract)) {
                        return ;
                    }
                    contract.stream().filter(co -> templates.contains(co.getTemplateCode()) && TradeBatchFileStatus.S.name().equals(co.getStatus())
                    ).collect(Collectors.toList()).forEach(co -> {
                        contractList.add(new ContractDetailFile()
                                .setBatchNo(tradeBatchFile.getBatchNo())
                                .setSceneType(ContractSubScene.APPLY_STEP.getContractScene())
                                .setBizSerial(creditApplyRecord.getRequestSerial())
                                .setTemplateCode(co.getTemplateCode())
                                .setContractPath(co.getContractPath())
                                .setBucketName(co.getBucketName())
                                .setUid(creditApplyRecord.getUid())
                                .setLineNo(contractList.size()+1)
                                .setChannel(rechargeRecordFileBO.getChannel())
                                .setCode(TradeBatchFileStatus.INIT.name())
                        );
                    });
                });
            }
            insertOrUpd(contractList);
            tradeBatchFile.setMessage(TradeBatchFileStatus.GOAL_PROCESSING.getMessage())
                    .setProcessStatus(TradeBatchFileStatus.GOAL_PROCESSING)
                    .setAddress(StrUtil.format("{}:{}", StrUtil.NULL ,contractList.size()))
            ;
        }
        if (CollectionUtils.isEmpty(contractList)){
            tradeBatchFile.setMessage(ResponseEnum.FILE_NOT_DATA.getMsg())
                    .setProcessStatus(TradeBatchFileStatus.S);
        }
        tradeBatchFileRepository.update(tradeBatchFile);
    }

    @Override
    protected void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile,
                                               int startLine, int endLine) {
        final int maxSelectNum = 10;
        final int pageSize = 100000;
        int currentSelectNum = 0;
        PageInfo<ContractDetailFile> page = null ;
        //当有一条记录返回true等待下一次执行
        boolean isErrorReturn = false;
        boolean hasNextPage = false;
        final RechargeReconFileBO.FileGwTransConfigur fileGwTrans = rechargeRecordFileBO.getFileGwTransConfigur().get(tradeBatchFile.getFileType());
        do {
            currentSelectNum++;
            page = rechargeRecordRepository
                    .findRechargeContractFileByPage(tradeBatchFile.getBatchNo(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
            List<ContractDetailFile> detailFile = page.getList();
            hasNextPage = detailFile.size() >= pageSize;
            if (CollectionUtils.isEmpty(detailFile) ) {
                continue;
            }
            for (ContractDetailFile contractDetail : detailFile) {
                contractDetail.setUpdatedAt(LocalDateTime.now());
                fileGwTrans.setSrcPath(contractDetail.getContractPath());
                FileGwTransferResponseBO fileGwTransResp = reconFileService.transfer(rechargeRecordFileBO, tradeBatchFile, fileGwTrans,
                        MapBuilder.<String,Object>create()
                                .put("bizSerial", contractDetail.getBizSerial())
                                .put("templateCode",contractDetail.getTemplateCode())
                                .build());
                if (fileGwTransResp != null
                        && Objects.equals(fileGwTransResp.getTransferSuccess(), Boolean.FALSE)) {
                    log.info("文件网关将协议上传到SFTP异常 等待下次执行 channel={},batchNo={},interfaceId={},code={},fileType={} "
                            ,rechargeRecordFileBO.getChannel(),rechargeRecordFileBO.getBatchNo(),
                            fileGwTrans.getInterfaceId(),fileGwTransResp.getCode(),tradeBatchFile.getFileName());
                    isErrorReturn = true;
                    return;
                }
                contractDetail.setCode(ResponseEnum.SUCCESS.name());
                contractDetailFileMapper.updateByPrimaryKey(contractDetail);
            }
        } while (currentSelectNum < maxSelectNum && hasNextPage);
        // 当都执行完成
        if (!isErrorReturn && currentSelectNum < maxSelectNum && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }
    }

    @Override
    public TradeBatchFileType getFileType() {
        return TradeBatchFileType.CREDIT_CONTRACT_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.O;
    }

    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return contractDetailFileMapper.batchInsertonDupkeyUpd((List<ContractDetailFile>) buffList);
    }

    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {

    }

    @Override
    public void reconTradeBatchExecPreNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
    }
}
