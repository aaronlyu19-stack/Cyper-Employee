package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.CompensateFileType;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.convertor.ReconFileMapping;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanCompensateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanCompensateDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq;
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
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * Copyright (C) 2025/10/15 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/15 10:33
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 代偿回灌文件解析器
 * @datetime 2025/10/15 10:33
 **/
@Service
public class CompensateRechargeReconActuator extends AbstractReconTradeFileProceActuator {
    public static final List<String> DEFAULT_FIELD_FORMAT_LOAN_COMPENSATE =
            Arrays.asList("batchNo", "bizKey", "uid", "billNo", "compensateType", "termNo", "compensateDate",
                    "compensateAmount", "compensatePrin", "compensateInt", "compensateGuarFee", "compensatePen");
    @Autowired
    private LoanCompensateDetailFileMapper loanCompensateDetailFileMapper;
    @Autowired
    private RechargeRecordRepository rechargeRecordRepository;
    @Autowired
    private OssService ossService;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return loanCompensateDetailFileMapper.batchInsertonDupkeyUpd((List<LoanCompensateDetailFile>) buffList);
    }

    @Override
    protected void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile, int startLine, int endLine) {
        final int maxSelectNum = 10;
        final int pageSize = 100000;
        int currentSelectNum = 0;
        PageInfo<LoanCompensateDetailFile> page = null;
        boolean hasNextPage = false;
        do {
            currentSelectNum++;
            page = rechargeRecordRepository
                    .findRechargeCompensateDetailFileByPage(tradeBatchFile.getBatchNo(), CompensateFileType.LOAN.name(), TradeBatchFileStatus.INIT.name(), 1, pageSize, startLine, endLine);
            List<LoanCompensateDetailFile> detailFile = page.getList();
            hasNextPage = detailFile.size() >= pageSize;
            if (CollectionUtils.isEmpty(detailFile)) {
                continue;
            }
            List<String> billNos = detailFile.stream()
                    .map(LoanCompensateDetailFile::getBillNo)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Map<String, Integer> billNo2TermNo = getBillNo2TermNo(tradeBatchFile.getBatchNo(), billNos);
            detailFile.forEach(detail -> {
                detail.setUpdatedAt(LocalDateTime.now());
                LendRecord lendR = lendRecordRepository.queryByChannelLoanIdAndChannel(detail.getBillNo(), tradeBatchFile.getChannel());
                if (lendR == null) {
                    detail.setCode(ResponseEnum.FILE_RECORD_NOT_EXIST.name());
                } else {
                    updateTermNo(detail, billNo2TermNo);
                    detail
                            .setBatchNo(tradeBatchFile.getBatchNo())
                            .setUid(lendR.getUid())
                            .setBillNo(lendR.getOrderNo())
                            .setAssetId(lendR.getAssetId())
                            .setChannel(tradeBatchFile.getChannel())
                            .setCode(ResponseEnum.SUCCESS.name())
                    ;
                }
                loanCompensateDetailFileMapper.updateByPrimaryKey(detail);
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
        List<LoanCompensateDetailFile> loanCompensateDetailFileList =
                rechargeRecordRepository
                        .findCompensateByTypeAndCodeAndIntervalLine(tradeBatchFile.getBatchNo(), CompensateFileType.LOAN.name(), ResponseEnum.SUCCESS.name(), null, null);
        List<String> dataList = ReconFileMapping.INSTANCE.convertCompensateFileToOssLine(loanCompensateDetailFileList);
        try (
                InputStream inputStream = IoUtil.toStream(CollUtil.join(dataList, "\n"), StandardCharsets.UTF_8)
        ) {
            ossService.uploadTxtFile(fileName, fileAddress, inputStream);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "写OSS异常", e);
        }
        boolean notifySuccess = reconFileService.notifyLoanCoreRecharge(tradeBatchFile.getBatchNo(), tradeBatchFile.getChannel(), Arrays.asList(
                new FileIncomeNoticeReq.FileIncomeItem()
                        .setTotalCount(Long.valueOf(dataList.size()))
                        .setFileType(RechargeFileTypeEnum.COMPENSATE.name())));
        ValidateUtil.checkArgument(notifySuccess, "通知zhxloancore回灌COMPENSATE_FILE文件入账失败");
    }

    @Override
    public TradeBatchFileType getFileType() {
        return TradeBatchFileType.COMPENSATE_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.I;
    }

    /**
     * 获取回购单对应的期数（起始期数）
     *
     * @param batchNo 批次号
     * @param billNos 外部订单号列表
     * @return Map<外部订单号, 回购起始期数>
     */
    protected Map<String, Integer> getBillNo2TermNo(String batchNo, List<String> billNos) {
        List<LoanCompensateDetailFile> loanCompensateDetailFileList =
                rechargeRecordRepository
                        .findCompensateByTypeAndBillNos(batchNo, CompensateFileType.TERM.name(), billNos);
        return loanCompensateDetailFileList.stream()
                .collect(Collectors.toMap(
                        LoanCompensateDetailFile::getBillNo,
                        LoanCompensateDetailFile::getTermNo,
                        Integer::min
                ));
    }

    /**
     * 更新回购起始期数
     *
     * @param detail        代偿文件
     * @param billNo2TermNo Map<外部订单号，回购起始期数>
     */
    protected void updateTermNo(LoanCompensateDetailFile detail, Map<String, Integer> billNo2TermNo) {
        if (detail.getTermNo() != null) return;
        Integer termNo = billNo2TermNo.get(detail.getBillNo());
        if (termNo != null) {
            detail.setTermNo(termNo);
        } else {
            detail.setCode(ResponseEnum.FILE_COMPENSATE_TERM_NOT_EXIST.name());
        }
    }
}