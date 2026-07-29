package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.convertor.ReconFileMapping;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanLendFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I;
import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.LEND_FILE;

/**
 * 借款回灌文件解析器
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
public class LendRechargeReconActuator extends AbstractReconTradeFileProceActuator {
    // 预标准文件头
    public static final List<String> DEFAULT_FIELD_FORMAT_LOAN_LEND = Arrays.asList("batchNo","billNo","uid","exBizOrderId","outOrderNo","fundOrderNo","lendDate","withDrawDate","loanPrincipal",
                    "loanTerm","lendPurpose","productCd","riskIntRate","bank","assetId","channel");
    
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private LoanLendFileMapper loanLendFileMapper;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private OssService ossService;
    
    
    @Override
    public TradeBatchFileType getFileType() {
        return LEND_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return I;
    }

    @Override
    protected void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile,
            int startLine, int endLine) {
        final int maxSelectNum = 10;
        final int pageSize = 100000;
        int currentSelectNum = 0;
        PageInfo<LoanLendFile> page = null ;
        boolean hasNextPage = false;
        do {
          currentSelectNum++;
          page = rechargeRecordRepository
                    .findRechargeLoanLendFileByPage(tradeBatchFile.getBatchNo(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
          List<LoanLendFile> detailFile = page.getList();
          hasNextPage = detailFile.size() >= pageSize;
          if (CollectionUtils.isEmpty(detailFile) ) {
              continue;
          }
          for (LoanLendFile loanLendFile : detailFile) {
              loanLendFile.setUpdatedAt(LocalDateTime.now());
              LendRecord lendR = lendRecordRepository.queryByChannelLoanIdAndChannel(loanLendFile.getOutOrderNo(), tradeBatchFile.getChannel());
              if (lendR == null) {
                  loanLendFile.setCode(ResponseEnum.FILE_RECORD_NOT_EXIST.name());
                  loanLendFileMapper.updateByPrimaryKey(loanLendFile);
                  continue ;
              } 
              List<LoanTermFile> term = rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(tradeBatchFile.getBatchNo(), loanLendFile.getOutOrderNo());
              if (CollectionUtils.isEmpty(term)) {
                  //当日分期记录不存在
                  loanLendFile.setCode(ResponseEnum.FILE_TERM_NOT_EXIST.name());
                  loanLendFileMapper.updateByPrimaryKey(loanLendFile);
                  continue ;
              } 
              LoanTermFile loanTerm = term.get(0);
              loanLendFile
              .setBatchNo(tradeBatchFile.getBatchNo())
              .setBillNo(lendR.getOrderNo())
              .setUid(lendR.getUid())
              .setExBizOrderId(lendR.getLendSerial())
              .setLendDate(lendR.getLendTime())
              .setLoanPrincipal(lendR.getAmount())
              .setLoanTerm(lendR.getStage())
              .setLendPurpose(lendR.getPurpose())
              .setBank(lendR.getBank())
              .setAssetId(lendR.getAssetId())
              .setRiskIntRate(Optional.ofNullable(loanTerm).map(LoanTermFile::getInterestRate).orElse(null))
              .setCode(ResponseEnum.SUCCESS.name());
              Optional.ofNullable(lendR.getLentTime()).ifPresent(loanLendFile::setWithDrawDate);
              // 如果detail表的interestRate 为null 或 为0时, 则从lendR中获取
              if (loanLendFile.getRiskIntRate() == null || loanLendFile.getRiskIntRate().compareTo(BigDecimal.ZERO) == 0) {
                  loanLendFile.setRiskIntRate(super.getLendFeeRateFromRecord(lendR));
              }
              loanLendFileMapper.updateByPrimaryKey(loanLendFile);
          }
        } while (currentSelectNum < maxSelectNum && hasNextPage);
        // 当都执行完成
        if (currentSelectNum < maxSelectNum && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }
    }
    
    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
        List<LoanLendFile> loanLendList = 
                             rechargeRecordRepository
                             .findLendByCodeAndIntervalLine(tradeBatchFile.getBatchNo(), ResponseEnum.SUCCESS.name(), null, null);
        List<String> dataList = ReconFileMapping.INSTANCE.convertLendFileToOssLine(loanLendList);
        try (
            InputStream inputStream = IoUtil.toStream(CollUtil.join(dataList, "\n"), StandardCharsets.UTF_8)
        ) {
            ossService.uploadTxtFile(fileName,fileAddress,inputStream);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),"写OSS异常", e);
        }
        boolean notifySuccess = reconFileService.notifyLoanCoreRecharge(tradeBatchFile.getBatchNo(), tradeBatchFile.getChannel(),Arrays.asList(
                new FileIncomeItem()
                .setTotalCount((long) dataList.size())
                .setFileType(RechargeFileTypeEnum.LEND.name())));
        ValidateUtil.checkArgument(notifySuccess, "通知zhxloancore回灌LEND_FILE文件入账失败");
    }
    
    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
          return loanLendFileMapper.batchInsertonDupkeyUpd((List<LoanLendFile>) buffList);
    }

}
