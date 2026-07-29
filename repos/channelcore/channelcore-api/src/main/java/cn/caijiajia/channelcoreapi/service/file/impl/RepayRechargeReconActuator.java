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
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanRepayDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I;
import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.REPAY_FILE;

/**
 * 还款回灌文件解析器
 *
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
public class RepayRechargeReconActuator extends AbstractReconTradeFileProceActuator {

    public static final List<String> DEFAULT_FIELD_FORMAT_LOAN_REPAY =
            Arrays.asList("batchNo","repaySerialNo","deductType","repayScene","uid","billNo","repayTime","repayAmount","termNo","repayPrin",
                    "repayInt","repayGuarFee","repayPen","repayPreFee","isCompensate");

    @Autowired
    private LoanRepayDetailFileMapper loanRepayDetailFileMapper;
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private OssService ossService;
    @Autowired
    private RepayRecordRepository repayRecordRepository;

    @Override
    public TradeBatchFileType getFileType() {
        return REPAY_FILE;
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
        PageInfo<LoanRepayDetailFile> page = null ;
        boolean hasNextPage = false;
        do {
          currentSelectNum++;
          page = rechargeRecordRepository
                    .findRechargeLoanRepayFileByPage(tradeBatchFile.getBatchNo(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
          List<LoanRepayDetailFile> detailFile = page.getList();
          hasNextPage = detailFile.size() >= pageSize;
          if (CollectionUtils.isEmpty(detailFile) ) {
              continue;
          }
          detailFile.forEach(detail ->{
              detail.setUpdatedAt(LocalDateTime.now());
              LendRecord lendR = lendRecordRepository.queryByChannelLoanIdAndChannel(detail.getBillNo(), tradeBatchFile.getChannel());
              if (lendR == null) {
                  detail.setCode(ResponseEnum.FILE_RECORD_NOT_EXIST.name());
              } else {
                  detail
                      .setBatchNo(tradeBatchFile.getBatchNo())
                      .setUid(lendR.getUid())
                      .setBillNo(lendR.getOrderNo())
                          .setAssetId(lendR.getAssetId())
                          .setChannel(tradeBatchFile.getChannel())
                      .setCode(ResponseEnum.SUCCESS.name())
                  ;
              }
              //校验还款金额
              checkRepayAmount(tradeBatchFile, detail);
              loanRepayDetailFileMapper.updateByPrimaryKey(detail);
          });

        } while (currentSelectNum < maxSelectNum && hasNextPage);
        // 当都执行完成
        if (currentSelectNum < maxSelectNum && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }
    }

    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
        List<LoanRepayDetailFile> loanRepayList =
                             rechargeRecordRepository
                             .findRepayByCodeAndIntervalLine(tradeBatchFile.getBatchNo(), ResponseEnum.SUCCESS.name(), null, null);
        List<String> dataList = ReconFileMapping.INSTANCE.convertRepayFileToOssLine(loanRepayList);
        try (
            InputStream inputStream = IoUtil.toStream(CollUtil.join(dataList, "\n"), StandardCharsets.UTF_8)
        ) {
            ossService.uploadTxtFile(fileName,fileAddress,inputStream);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),"写OSS异常", e);
        }
        boolean notifySuccess = reconFileService.notifyLoanCoreRecharge(tradeBatchFile.getBatchNo(), tradeBatchFile.getChannel(),Arrays.asList(
                new FileIncomeItem()
                .setTotalCount(Long.valueOf(dataList.size()))
                .setFileType(RechargeFileTypeEnum.REPAY.name())));
        ValidateUtil.checkArgument(notifySuccess, "通知zhxloancore回灌REPAY_FILE文件入账失败");
    }


    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return loanRepayDetailFileMapper.batchInsertonDupkeyUpd((List<LoanRepayDetailFile>) buffList);
    }

    private void checkRepayAmount(TradeBatchFile tradeBatchFile, LoanRepayDetailFile detail) {
        String channel = tradeBatchFile.getChannel();
        String repaySerialNo = detail.getRepaySerialNo();
        String billNo = detail.getBillNo();
        String batchNo = tradeBatchFile.getBatchNo();

        List<RepayRecord> repayRecordList = repayRecordRepository.queryListByChannelSerialAndChannelAndOrderNo(channel, repaySerialNo, billNo);
        if(CollectionUtils.isNotEmpty(repayRecordList)) {
            Integer repayAmount = repayRecordList.stream().mapToInt(RepayRecord::getRepayAmount).sum();
            Condition<LoanRepayDetailFile> condition = new Condition<>(LoanRepayDetailFile.class);
            condition.and()
                    .andEqual(LoanRepayDetailFile::getBatchNo, batchNo)
                    .andEqual(LoanRepayDetailFile::getRepaySerialNo, repaySerialNo)
                    .andEqual(LoanRepayDetailFile::getBillNo, billNo);
            List<LoanRepayDetailFile> repayDetailFileList = loanRepayDetailFileMapper.findAllByCondition(condition);
            Integer repayDetailAmount = repayDetailFileList.stream().mapToInt(LoanRepayDetailFile::getRepayAmount).sum();
            if (!Objects.equals(repayDetailAmount, repayAmount)) {
                log.warn("还款金额不一致, batchNo: {}, repaySerialNo: {}, billNo: {}, repayAmount: {}, repayDetailAmount: {}",
                        batchNo, repaySerialNo, billNo, repayAmount, repayDetailAmount);
            }
        }
    }

}
