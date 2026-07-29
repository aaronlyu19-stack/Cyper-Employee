package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.ContractDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.*;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 协议回灌解析器
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
public class ContractRechargeReconActuator extends AbstractReconTradeFileProceActuator {
    public static final List<String> DEFAULT_FIELD_FORMAT_CONTRACT = Arrays.asList("batchNo","sceneType","templateCode","bizSerial","contractPath","bucketName","channel");
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private ContractDetailFileMapper contractDetailFileMapper;
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private CreditApplyRepository creditApplyRepository;

    @Override
    public TradeBatchFileType getFileType() {
        return TradeBatchFileType.CONTRACT_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.I;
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
        do {
          currentSelectNum++;
          page = rechargeRecordRepository
                    .findRechargeContractFileByPage(tradeBatchFile.getBatchNo(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
          List<ContractDetailFile> detailFile = page.getList();
          hasNextPage = detailFile.size() >= pageSize;
          if (CollectionUtils.isEmpty(detailFile) ) {
              continue;
          }
          for (ContractDetailFile detail : detailFile) {
              IContractDelegator contractDelegator = delegatorFactory.getDelegator(IContractDelegator.class);
              ContractRechargeBO contractRecharge = new ContractRechargeBO();
              detail.setUpdatedAt(LocalDateTime.now());
              // 借款环节协议
              if (detail.getSceneType() == ContractScene.LEND) {
                  LendRecord lendR = lendRecordRepository.queryByChannelSerialAndChannel(detail.getBizSerial(), tradeBatchFile.getChannel());
                  if (lendR != null) {
                      contractRecharge.setBizSerial(lendR.getLendSerial()) ;
                      contractRecharge.setUid(lendR.getUid());
                  }
              }
              // 授信环节协议
              if (detail.getSceneType() == ContractScene.CREDIT_APPLY) {
                  CreditApplyRecord creditR = creditApplyRepository.findByChannelAndRequestSerial(tradeBatchFile.getChannel(), detail.getBizSerial());
                  if (creditR != null) {
                      contractRecharge.setBizSerial(creditR.getLawId()) ;
                      contractRecharge.setUid(creditR.getUid()) ;
                  }
              } 
              if (StringUtils.isBlank(contractRecharge.getUid())) {
                  detail.setCode(ResponseEnum.FILE_CONTRACT_RECORD_NOT_EXIST.name());
                  contractDetailFileMapper.updateByPrimaryKey(detail);
                  continue;
              } 
              contractRecharge.setBucketName(detail.getBucketName())
                              .setFilePath(detail.getContractPath())
                              .setTemplateCode(detail.getTemplateCode())
              ;
              try {
                  // 关联到数据调用协议回灌操作
                  List<ContractRechargeBO> contractBOList = contractDelegator.contractRecharge(Collections.singletonList(contractRecharge));
                  if (CollectionUtils.isEmpty(contractBOList)) {
                      detail.setMessage("协议回灌返回异常");
                      isErrorReturn = true;
                      return ;
                  }
                  ContractRechargeBO contractBO = contractBOList.get(0);
                  if (ResponseEnum.SUCCESS == contractBO.getCode()) {
                      detail.setCode(ResponseEnum.SUCCESS.name())
                      .setMessage(ResponseEnum.SUCCESS.getMsg());
                  } else {
                      detail.setMessage("协议回灌返回异常");
                      isErrorReturn = true;
                  }
                  contractDetailFileMapper.updateByPrimaryKey(detail);
              } catch (Exception e) {
                  log.warn("回灌协议失败,等待下次执行",e);
                  return ;
              }
          }
          
        } while (currentSelectNum < maxSelectNum && hasNextPage);
        
        // 当都执行完成
        if (!isErrorReturn && currentSelectNum < maxSelectNum && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }
    }
    
    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
    }
    
    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return contractDetailFileMapper.batchInsertonDupkeyUpd((List<ContractDetailFile>) buffList);
    }

}
