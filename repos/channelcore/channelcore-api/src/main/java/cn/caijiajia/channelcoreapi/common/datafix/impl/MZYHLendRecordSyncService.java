package cn.caijiajia.channelcoreapi.common.datafix.impl;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.domain.file.LendRecordSyncBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendLoanedNotifyBO;
import cn.caijiajia.channelcoreapi.repository.DataRepairRecordRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanLendFile;
import cn.caijiajia.channelcoreapi.service.lend.LendTradeengineService;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * Copyright (C) 2025/12/23 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/12/23 17:18
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 同步借款记录
 * @datetime 2025/12/23 17:18
 **/
@Slf4j
@Service
public class MZYHLendRecordSyncService {
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;

    @Autowired
    private LendRecordRepository lendRecordRepository;

    @Autowired
    private LendTradeengineService lendTradeengineService;

    @Autowired
    private DataRepairRecordRepository dataRepairRecordRepository;

    private static final String CHANNEL = "RD_MZYH";
    private static final String BATCH_NO_SEPARATOR = "-";
    private static final int PAGE_SIZE = 100;

    public void execute(LendRecordSyncBO lendRecordSyncBO) {
        final String batchNo = StringUtils.isNotBlank(lendRecordSyncBO.getBatchNo())? lendRecordSyncBO.getBatchNo() : getDefaultBatchNo();

        log.info("开始执行借款记录同步, 批次号={}", batchNo);
        int currentPage = 1;
        boolean hasNextPage = true;
        int totalProcessed = 0;
        int successCount = 0;
        int failedCount = 0;
        int skippedCount = 0;

        while (hasNextPage) {
            PageInfo<LoanLendFile> page = rechargeRecordRepository.findRechargeLoanLendFileByPage(
                    batchNo,
                    ResponseEnum.SUCCESS.name(),
                    currentPage,
                    PAGE_SIZE,
                    null,
                    null
            );
            List<LoanLendFile> loanLendFiles = page.getList();
            if (loanLendFiles == null || loanLendFiles.isEmpty()) {
                break;
            }

            log.info("处理第{}页, 本页记录数={}", currentPage, loanLendFiles.size());

            for (LoanLendFile loanLendFile : loanLendFiles) {
                totalProcessed++;
                LendRecord lendRecord = lendRecordRepository.queryByChannelLoanIdAndChannel(
                        loanLendFile.getOutOrderNo(),
                        loanLendFile.getChannel()
                );
                // 借款记录不存在或已经是成功状态，跳过
                if (Objects.isNull(lendRecord) || LendStatus.SUCCESS.equals(lendRecord.getLoanStatus())) {
                    skippedCount++;
                    continue;
                }
                DataRepairRecord dataRepairRecord = dataRepairRecordRepository.init(new DataRepairRecord()
                        .setBatchNo(batchNo)
                        .setBizKey(getBizKey())
                        .setUid(lendRecord.getUid())
                        .setChannel(loanLendFile.getChannel())
                        .setExtInfo(buildExtInfo(lendRecord))
                        .setDealStatus(DealStatus.INIT)
                );
                try {
                    // 通知TE入账
                    notifyTradeEngine(lendRecord, loanLendFile);
                    dataRepairRecordRepository.update(dataRepairRecord, DealStatus.SUCCESS, null);
                    successCount++;
                    log.info("同步借款记录成功, lendSerial={}, channelLoanId={}",
                            lendRecord.getLendSerial(), lendRecord.getChannelLoanId());
                } catch (Exception e) {
                    failedCount++;
                    log.error("同步借款记录失败, lendSerial={}, channelLoanId={}, error={}",
                            lendRecord.getLendSerial(),
                            lendRecord.getChannelLoanId(),
                            e.getMessage(), e);
                    dataRepairRecordRepository.update(dataRepairRecord, DealStatus.FAILED, e.getMessage());
                }
            }
            hasNextPage = page.isHasNextPage();
            currentPage++;
        }
        log.info("借款记录同步完成, 批次号={}, 总处理={}, 成功={}, 失败={}, 跳过={}",
                batchNo, totalProcessed, successCount, failedCount, skippedCount);
    }

    /**
     * 通知TE入账
     *
     * @param lendRecord   借款记录
     * @param loanLendFile 放款文件记录
     */
    private void notifyTradeEngine(LendRecord lendRecord, LoanLendFile loanLendFile) {
        try {
            // 构造通知TE入账对象
            LendLoanedNotifyBO lendLoanedNotifyBO = new LendLoanedNotifyBO()
                    .setLoanStatus(TeLendStatus.LEND_SUCCESS.name())
                    .setLendTime(loanLendFile.getWithDrawDate())
                    .setChannel(lendRecord.getChannel())
                    .setChannelLoanId(lendRecord.getChannelLoanId())
                    .setLendSerial(lendRecord.getLendSerial())
                    .setChannelLendSerial(lendRecord.getChannelLendSerial());
            // TE入账
            boolean notifySuccess = lendTradeengineService.lendLoanedNotify(lendLoanedNotifyBO);
            if (notifySuccess) {
                log.info("TE入账成功, lendSerial={}, channelLoanId={}", lendRecord.getLendSerial(), lendRecord.getChannelLoanId());
                return;
            }
            String errorMsg = String.format("TE入账失败, lendSerial=%s, channelLoanId=%s, channel=%s",
                    lendRecord.getLendSerial(), lendRecord.getChannelLoanId(), lendRecord.getChannel());
            throw new RuntimeException(errorMsg);
        } catch (Exception e) {
            String errorMsg = String.format("通知TE入账异常, lendSerial=%s, channelLoanId=%s, channel=%s, error=%s",
                    lendRecord.getLendSerial(), lendRecord.getChannelLoanId(), lendRecord.getChannel(), e.getMessage());
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }

    /**
     * 构造扩展信息
     *
     * @param lendRecord 借款记录
     * @return 扩展信息
     */
    private String buildExtInfo(LendRecord lendRecord) {
        Map<String, String> map = new HashMap<>();
        map.put("order_no", lendRecord.getOrderNo());
        map.put("channel_loan_id", lendRecord.getChannelLoanId());
        return JSON.toJSONString(map);
    }

    /**
     * 获取业务标识
     *
     * @return 业务标识
     */
    public String getBizKey() {
        return "MZYH_LEND_RECORD_SYNC";
    }

    /**
     * 获取默认批次号
     *
     * @return 默认批次号，默认前一天
     */
    public String getDefaultBatchNo() {
        return CHANNEL +
                BATCH_NO_SEPARATOR +
                LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                BATCH_NO_SEPARATOR +
                Constants.ZERO;
    }
}
