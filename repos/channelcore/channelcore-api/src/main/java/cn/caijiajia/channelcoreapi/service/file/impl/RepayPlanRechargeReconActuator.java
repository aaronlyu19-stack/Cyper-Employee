package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.FileTag;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.convertor.ReconFileMapping;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.LendTermSnapshotRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanTermFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
import cn.caijiajia.channelcoreapi.repository.po.LoanTermFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;
import cn.caijiajia.loancore.common.type.RechargeFileTypeEnum;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I;
import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.REPAY_PLAN_FILE;

/**
 * 还款计划回灌文件解析器
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
public class RepayPlanRechargeReconActuator extends AbstractReconTradeFileProceActuator{
    public static final List<String> DEFAULT_FIELD_FORMAT_LOAN_TERM =
            Arrays.asList("batchNo","outOrderNo","billNo","uid","termNo","pmtDueDate","schdTotalPrin","schdTotalInt","schdTotalGuarFee","schdTotalPen",
                    "schdTotalPreFee","interestRate");
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private LendTermSnapshotRepository lendTermSnapshotRepository;
    @Autowired
    private LoanTermFileMapper loanTermFileMapper;
    @Autowired
    private OssService ossService;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private LockService lockService;

    @Override
    public TradeBatchFileType getFileType() {
        return REPAY_PLAN_FILE;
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
        PageInfo<LoanTermFile> page = null ;
        boolean hasNextPage = false;
        do {
          currentSelectNum++;
          page = rechargeRecordRepository
                    .findRechargeLoanTermFileByPage(tradeBatchFile.getBatchNo(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
          List<LoanTermFile> detailFile = page.getList();
          hasNextPage = detailFile.size() >= pageSize;
          if (CollectionUtils.isEmpty(detailFile) ) {
              continue;
          }
          detailFile.forEach(detail ->{
              detail.setUpdatedAt(LocalDateTime.now());
              LendRecord lendR = lendRecordRepository.queryByChannelLoanIdAndChannel(detail.getOutOrderNo(), tradeBatchFile.getChannel());
              if (lendR == null) {
                  detail.setCode(ResponseEnum.FILE_RECORD_NOT_EXIST.name());
              } else {
                  detail
                      .setBatchNo(tradeBatchFile.getBatchNo())
                      .setBillNo(lendR.getOrderNo())
                      .setUid(lendR.getUid())
                          .setAssetId(lendR.getAssetId())
                          .setChannel(tradeBatchFile.getChannel())
                      .setCode(ResponseEnum.SUCCESS.name())
                  ;
                  // 填充缺失的分期计划数据
                  this.fillMissingTermsFromSnapshot(tradeBatchFile.getBatchNo(), lendR);
                  // 如果detail表的interestRate 为null 或 为0时, 则从lendR中获取
                  if (detail.getInterestRate() == null || detail.getInterestRate().compareTo(BigDecimal.ZERO) == 0) {
                      detail.setInterestRate(super.getLendFeeRateFromRecord(lendR));
                  }
              }
              loanTermFileMapper.updateByPrimaryKey(detail);
          });
        } while (currentSelectNum < maxSelectNum && hasNextPage);
        // 当都执行完成
        if (currentSelectNum < maxSelectNum && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }        
    }

    /**
     * 填充缺失的分期计划数据
     * <p>
     * 当还款计划文件中的分期数据不完整时,从借款分期计划快照(lend_term_snapshot)中补充数据
     * </p>
     *
     * @param batchNo    批次号
     * @param lendRecord 借款记录
     */
    private void fillMissingTermsFromSnapshot(String batchNo, LendRecord lendRecord) {
        // 使用分布式锁防止并发填充同一订单的分期数据
        String lockKey = String.format(LockKey.FILL_TERM_SNAPSHOT_LOCK_KEY, batchNo, lendRecord.getChannelLoanId());
        lockService.lock(lockKey, () -> {
            try {
                // 1. 按batchNo和outOrderNo查询已有的LoanTermFile记录
                List<LoanTermFile> existingTermFiles = rechargeRecordRepository
                        .findTermByBatchNoAndOutOrderNo(batchNo, lendRecord.getChannelLoanId());

                // 2. 检查总条数是否等于lendRecord中的stage
                Integer expectedStage = lendRecord.getStage();
                if (expectedStage == null || expectedStage <= 0) {
                    log.warn("借款记录的分期数无效, orderNo: {}, stage: {}", lendRecord.getOrderNo(), expectedStage);
                    return null;
                }

                int existingCount = CollectionUtils.size(existingTermFiles);
                if (existingCount == expectedStage) {
                    log.info("分期计划数据已完整, orderNo: {}, 期数: {}/{}", lendRecord.getOrderNo(), existingCount, expectedStage);
                    return null;
                }

                log.info("分期计划数据不完整, orderNo: {}, 已有期数: {}, 期望期数: {}, 开始从快照补充",
                        lendRecord.getOrderNo(), existingCount, expectedStage);

                // 3. 按channelOrderNo查询lendTermSnapshot
                List<LendTermSnapshot> snapshots = lendTermSnapshotRepository
                        .findByChannelOrderNo(lendRecord.getChannel(), lendRecord.getChannelLoanId());

                if (CollectionUtils.isEmpty(snapshots)) {
                    log.warn("未找到借款分期计划快照, channelOrderNo: {}", lendRecord.getChannelLoanId());
                    return null;
                }

                // 4. 从快照中筛选出缺失的期数,并转换为LoanTermFile
                List<LoanTermFile> missingTermFiles = snapshots.stream()
                        .map(snapshot -> convertSnapshotToLoanTermFile(snapshot, batchNo, lendRecord))
                        .collect(Collectors.toList());

                // 5. 批量插入补充的数据,添加file_tag标识
                int insertedCount = loanTermFileMapper.batchInsertonDupkeyUpd(missingTermFiles);
                log.info("成功从快照补充分期计划数据, orderNo: {}, 补充期数: {}", lendRecord.getOrderNo(), insertedCount);
                return insertedCount;

            } catch (Exception e) {
                log.error("填充分期计划数据失败, batchNo: {}, orderNo: {}", batchNo, lendRecord.getOrderNo(), e);
                // 不抛出异常,避免影响主流程
                return null;
            }
        });
    }

    /**
     * 将LendTermSnapshot转换为LoanTermFile
     *
     * @param snapshot   分期计划快照
     * @param batchNo    批次号
     * @param lendRecord 借款记录
     * @return LoanTermFile
     */
    private LoanTermFile convertSnapshotToLoanTermFile(LendTermSnapshot snapshot, String batchNo, LendRecord lendRecord) {
        LocalDateTime now = LocalDateTime.now();
        return new LoanTermFile()
                .setBatchNo(batchNo)
                .setOutOrderNo(lendRecord.getChannelLoanId())
                .setBillNo(lendRecord.getOrderNo())
                .setUid(lendRecord.getUid())
                .setTermNo(snapshot.getTermNo())
                .setPmtDueDate(snapshot.getPmtDueDate())
                .setSchdTotalPrin(snapshot.getSchdTotalPrin())
                .setSchdTotalInt(snapshot.getSchdTotalInt())
                .setSchdTotalGuarFee(snapshot.getSchdTotalGuarFee())
                .setSchdTotalPen(snapshot.getSchdTotalPen())
                .setSchdTotalPreFee(snapshot.getSchdTotalPreFee())
                .setInterestRate(super.convertFeeRateToDecimal(snapshot.getInterestRate()))
                .setCode(ResponseEnum.SUCCESS.name())
                .setFileTag(FileTag.LEND_SNAPSHOT.getCode())  // 标识数据来源于借款快照
                .setCreatedAt(now)
                .setUpdatedAt(now);
    }

    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
        int fileTotalCount = 0;
        String localFilePath = StrUtil.format("/tmp/recon/{}/{}/{}", tradeBatchFile.getChannel(), tradeBatchFile.getBatchNo(), fileName);
        Path temporaryPath = Paths.get(localFilePath);
        Path parentDir = temporaryPath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                Files.createDirectories(parentDir);
            } catch (IOException e) {
                throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),
                        StrUtil.format("创建临时文件目录异常,channel={}", tradeBatchFile.getChannel())
                        , e);
            }
        }
        // 分期计划文件会比较大,分页写入临时文件
        final int maxSelectNum = 100;
        final int pageSize = 100000;
        int currentSelectNum = 0;
        try {
            PageInfo<LoanTermFile> page = null ;
            boolean hasNextPage = false;
            do {
              currentSelectNum++;
              page = rechargeRecordRepository
                        .findRechargeLoanTermFileByPage(tradeBatchFile.getBatchNo(), ResponseEnum.SUCCESS.name(), currentSelectNum, pageSize, null, null);
              if (currentSelectNum == 1) {
                  ValidateUtil.checkArgument(page.getPageNum() < maxSelectNum, StrUtil.format("数据过大,不能超过{}*{}",maxSelectNum,pageSize) );
              }
              List<LoanTermFile> detailFile = page.getList();
              hasNextPage = detailFile.size() >= pageSize;
              if (CollectionUtils.isEmpty(detailFile) ) {
                  continue;
              }
              List<String> dataList = ReconFileMapping.INSTANCE.convertRepayPlanFileToOssLine( page.getList());
              fileTotalCount = dataList.size() + fileTotalCount;
              FileUtil.appendLines(dataList, localFilePath, CharsetUtil.CHARSET_UTF_8);
            } while (currentSelectNum < maxSelectNum && hasNextPage);
        } catch (Exception e) {
            final boolean deleteQuietly = FileUtils.deleteQuietly(new File(localFilePath));
            log.info("{}-{} 删除临时文件结果 {}！", tradeBatchFile.getChannel(), localFilePath, deleteQuietly);
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),
                    StrUtil.format("写入临时文件异常,channel={}", tradeBatchFile.getChannel())
                    , e);
        }
        
        File file = new File(localFilePath);
        if (!file.exists()) {
            try {
                // 创建空文件
                FileUtils.writeByteArrayToFile(file, "".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),
                        StrUtil.format("创建空文件异常,batchNo={}", tradeBatchFile.getBatchNo())
                        , e);
            }
        }
        try (FileInputStream stpPutInp = new FileInputStream(file)) {
            String fileFullName = StrUtil.format("{}/{}", fileAddress, fileName);
            log.info("{} 开始上传文件,本地文件 {}, oss文件 {}", tradeBatchFile.getChannel(), localFilePath, fileFullName);
            ossService.uploadTxtFile(fileName, fileAddress, stpPutInp);
            log.info("{} 上传文件成功,本地文件 {}, oss文件 {}", tradeBatchFile.getChannel(), localFilePath, fileFullName);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(),
                    StrUtil.format("操作文件异常,channel={}", tradeBatchFile.getChannel())
                    , e);
        } finally {
            final boolean deleteQuietly = FileUtils.deleteQuietly(file);
            log.info("{}-{} 删除临时文件结果 {}！", tradeBatchFile.getChannel(), localFilePath, deleteQuietly);
        }
        boolean notifySuccess = reconFileService.notifyLoanCoreRecharge(tradeBatchFile.getBatchNo(), tradeBatchFile.getChannel(),Arrays.asList(
                new FileIncomeItem()
                .setTotalCount(Long.valueOf(fileTotalCount))
                .setFileType(RechargeFileTypeEnum.TERM_PLAN.name())));
        ValidateUtil.checkArgument(notifySuccess, "通知zhxloancore回灌REPAY_PLAN_FILE文件入账失败");
    }
    
    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return loanTermFileMapper.batchInsertonDupkeyUpd((List<LoanTermFile>) buffList);
    }

}
