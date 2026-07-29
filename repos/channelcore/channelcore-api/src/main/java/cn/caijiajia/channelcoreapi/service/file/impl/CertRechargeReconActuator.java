package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.repository.CertificateDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.CertificateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.CertificateDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.SETTLE_CERT_TRANSFER_ERROR;

/**
 * 协议回灌解析器 - 凭证文件
 * <p>
 * 负责处理凭证文件的回灌,包括:
 * <ul>
 *   <li>放款凭证 (LOAN_CERT)</li>
 *   <li>代偿凭证 (COMPENSATION_CERT)</li>
 * </ul>
 * 主要流程:
 * <ol>
 *   <li>从数据库分页查询待处理的凭证记录</li>
 *   <li>根据借款记录补充 UID</li>
 *   <li>通过文件网关推送凭证文件</li>
 *   <li>调用 loancore 进行凭证同步</li>
 *   <li>更新凭证处理状态</li>
 * </ol>
 * </p>
 *
 * @author shaowei.duan
 * @date 2025-11-10
 */
@Service
public class CertRechargeReconActuator extends AbstractReconTradeFileProceActuator {

    /**
     * 凭证文件默认字段格式
     */
    public static final List<String> DEFAULT_FIELD_FORMAT_CONTRACT = Arrays.asList(
            "batchNo", "channel", "biz_serial", "uid",
            "bill_no", "bank", "certificate_type", "bucket_name", "file_path"
    );

    /**
     * 单次查询最大执行次数
     */
    private static final int MAX_SELECT_NUM = 10;

    /**
     * 分页查询每页大小
     * 设置为 1000 避免单次加载过多数据导致 OOM
     */
    private static final int PAGE_SIZE = 1000;

    /**
     * 扩展字段默认容量
     */
    private static final int EXT_FIELD_CAPACITY = 16;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private CertificateDetailFileMapper certificateDetailFileMapper;
    @Autowired
    private CertificateDetailFileRepository certificateDetailFileRepository;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private FileGwService fileGwService;

    @Override
    public TradeBatchFileType getFileType() {
        return TradeBatchFileType.CERT_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.I;
    }

    /**
     * 将预处理数据转换为正式数据
     * <p>
     * 分页处理凭证文件回灌:
     * <ol>
     *   <li>分页查询待处理的凭证记录</li>
     *   <li>批量查询借款记录,避免 N+1 问题</li>
     *   <li>通过文件网关推送凭证文件</li>
     *   <li>调用 loancore 进行凭证同步</li>
     *   <li>更新处理状态</li>
     * </ol>
     * </p>
     *
     * @param rechargeRecordFileBO 回灌文件业务对象
     * @param sharding             分片详情
     * @param tradeBatchFile       批次文件
     * @param startLine            起始行
     * @param endLine              结束行
     */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO,
                                                TradeBatchDetailFile sharding,
                                                TradeBatchFile tradeBatchFile,
                                                int startLine,
                                                int endLine) {
        final ILoanDelegator loanDelegator = delegatorFactory.getDelegator(ILoanDelegator.class);
        int currentSelectNum = 0;
        // 当有一条记录返回 true 等待下一次执行
        boolean hasError = false;
        boolean hasNextPage;

        do {
            currentSelectNum++;
            // 分页查询待处理的凭证记录
            PageInfo<CertificateDetailFile> page = certificateDetailFileRepository
                    .findRechargeCertificateFileByPage(
                            tradeBatchFile.getBatchNo(),
                            TradeBatchFileStatus.INIT.name(),
                            1,
                            PAGE_SIZE,
                            startLine,
                            endLine);

            List<CertificateDetailFile> detailFileList = page.getList();
            hasNextPage = detailFileList.size() >= PAGE_SIZE;

            // 跳过空列表
            if (CollectionUtils.isEmpty(detailFileList)) {
                continue;
            }

            // 批量查询借款记录,避免 N+1 查询问题
            Map<String, LendRecord> lendRecordMap = batchQueryLendRecords(detailFileList, tradeBatchFile.getChannel());

            // 处理每条凭证记录
            for (CertificateDetailFile detail : detailFileList) {
                boolean success = processCertificateDetailWithCache(detail, tradeBatchFile, loanDelegator,
                                                                     rechargeRecordFileBO, lendRecordMap);
                if (!success) {
                    hasError = true;
                }
            }

        } while (currentSelectNum < MAX_SELECT_NUM && hasNextPage);

        // 检查是否达到最大查询次数但仍有未处理数据
        if (currentSelectNum >= MAX_SELECT_NUM && hasNextPage) {
            log.warn("批次数据未处理完成 - batchNo:{}, 已处理页数:{}, 仍有剩余数据未处理,请检查数据量",
                     tradeBatchFile.getBatchNo(), currentSelectNum);
        }

        // 所有记录都处理完成且无错误,更新分片状态为成功
        if (!hasError && !hasNextPage) {
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
        }
    }

    /**
     * 批量查询借款记录,避免 N+1 查询问题
     *
     * @param detailFileList 凭证详情列表
     * @param channel        渠道
     * @return bizSerial -> LendRecord 映射
     */
    private Map<String, LendRecord> batchQueryLendRecords(List<CertificateDetailFile> detailFileList, String channel) {
        // 提取所有 bizSerial
        List<String> bizSerials = detailFileList.stream()
                .map(CertificateDetailFile::getBizSerial)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(bizSerials)) {
            return Collections.emptyMap();
        }

        // 批量查询借款记录
        List<LendRecord> lendRecords = lendRecordRepository.queryByChannelLoanIdsAndChannel(bizSerials, channel);

        // 转换为 Map 便于快速查找
        return lendRecords.stream()
                .collect(Collectors.toMap(LendRecord::getChannelLoanId, Function.identity(), (v1, v2) -> v1));
    }

    /**
     * 使用缓存的借款记录处理单条凭证记录
     *
     * @param detail               凭证详情
     * @param tradeBatchFile       批次文件
     * @param loanDelegator        loan 委托
     * @param rechargeRecordFileBO 回灌文件业务对象
     * @param lendRecordMap        借款记录缓存
     * @return true-处理成功, false-处理失败
     */
    private boolean processCertificateDetailWithCache(CertificateDetailFile detail,
                                                       TradeBatchFile tradeBatchFile,
                                                       ILoanDelegator loanDelegator,
                                                       RechargeReconFileBO rechargeRecordFileBO,
                                                       Map<String, LendRecord> lendRecordMap) {
        try {
            // 2. 从缓存中获取借款记录
            LendRecord lendRecord = lendRecordMap.get(detail.getBizSerial());

            if (lendRecord == null) {
                log.warn("借款记录不存在 - bizSerial:{}, channel:{}",
                        detail.getBizSerial(), tradeBatchFile.getChannel());
                detail.setCode(ResponseEnum.FILE_CONTRACT_RECORD_NOT_EXIST.name())
                        .setMessage(ResponseEnum.FILE_CONTRACT_RECORD_NOT_EXIST.getMsg());
                certificateDetailFileRepository.updateById(detail);
                return true;
            }

            // 补充数据
            detail.setUid(lendRecord.getUid());
            detail.setBillNo(lendRecord.getOrderNo());
            detail.setBank(lendRecord.getBank());

            // 3. 推送文件并同步凭证
            boolean syncSuccess = transferAndSyncCertificate(detail, lendRecord, loanDelegator, rechargeRecordFileBO);

            // 4. 保存凭证同步结果
            if (syncSuccess) {
                detail.setCode(ResponseEnum.SUCCESS.name())
                        .setMessage(ResponseEnum.SUCCESS.getMsg());
            } else {
                detail.setMessage("凭证同步失败");
            }

            certificateDetailFileRepository.updateById(detail);
            return syncSuccess;

        } catch (ApiBizException e) {
            // 业务异常:记录日志,继续处理下一条
            log.warn("凭证处理业务异常 - bizSerial:{}, certificateType:{}, errorCode:{}, message:{}",
                    detail.getBizSerial(), detail.getCertificateType(), e.getErrorCode(), e.getMessage());
            detail.setCode(String.valueOf(e.getErrorCode()))
                    .setMessage("业务异常: " + e.getMessage());
            certificateDetailFileRepository.updateById(detail);
            return false;
        } catch (Exception e) {
            // 系统异常:记录日志,抛出异常,中断处理
            log.error("凭证处理系统异常 - bizSerial:{}, certificateType:{}, 系统将中断批次处理",
                    detail.getBizSerial(), detail.getCertificateType(), e);
            throw new RuntimeException("系统异常,中断批次处理 - bizSerial: " + detail.getBizSerial(), e);
        }
    }

    /**
     * 推送文件并同步凭证到 loancore
     *
     * @param detail               凭证详情
     * @param lendRecord           借款记录
     * @param loanDelegator        loan 委托
     * @param rechargeRecordFileBO 回灌文件业务对象
     * @return true-同步成功, false-同步失败
     */
    private boolean transferAndSyncCertificate(CertificateDetailFile detail,
                                                LendRecord lendRecord,
                                                ILoanDelegator loanDelegator,
                                                RechargeReconFileBO rechargeRecordFileBO) {
        try {
            // 1. 推送文件到文件网关
            FileGwTransferResponseBO transferResponse = transferFileToGateway(detail, rechargeRecordFileBO, lendRecord);

            // 2. 构建凭证同步请求
            CertificateSyncBO certificateSyncBO = buildCertificateSyncBO(
                    detail,
                    lendRecord,
                    transferResponse.getDstPath());

            // 3. 调用 loancore 进行凭证同步
            boolean syncSuccess = loanDelegator.certificateSync(Lists.newArrayList(certificateSyncBO));

            if (syncSuccess) {
                log.info("凭证同步成功 - uid:{}, orderNo:{}, type:{}",
                        detail.getUid(), lendRecord.getOrderNo(), certificateSyncBO.getCertificateType());
            } else {
                log.warn("凭证同步失败 - uid:{}, orderNo:{}, type:{}",
                        detail.getUid(), lendRecord.getOrderNo(), certificateSyncBO.getCertificateType());
            }

            return syncSuccess;

        } catch (Exception e) {
            log.warn("凭证推送或同步失败,等待下次执行 - uid:{}, orderNo:{}",
                    detail.getUid(), lendRecord.getOrderNo(), e);
            return false;
        }
    }

    /**
     * 推送文件到文件网关
     *
     * @param detail               凭证详情
     * @param rechargeRecordFileBO 回灌文件业务对象
     * @param lendRecord           借款记录
     * @return 文件网关响应
     */
    private FileGwTransferResponseBO transferFileToGateway(CertificateDetailFile detail,
                                                           RechargeReconFileBO rechargeRecordFileBO,
                                                           LendRecord lendRecord) {
        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(RandomUtil.uuid());
        fileGwTransferBO.setInterfaceId("d.zhxchannelcore.common.i.certificate_sync");
        fileGwTransferBO.setSrcPath(detail.getFilePath());
        fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());

        // 构建扩展字段
        Map<String, Object> extField = new HashMap<>(EXT_FIELD_CAPACITY);
        extField.put("timestamp", System.currentTimeMillis());
        extField.put("certificateType", detail.getCertificateType());
        extField.put("orderNo", lendRecord.getOrderNo());

        Date startDate = ObjectUtil.defaultIfNull(
                DateUtil.toDate(rechargeRecordFileBO.getStartDate()),
                new Date());
        extField.put("startDateYYYMMDD",
                cn.hutool.core.date.DateUtil.format(startDate, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR));

        fileGwTransferBO.setExtField(extField);

        final FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);
        if (fileGwTransferResponseBO == null || !Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE)) {
            log.warn("凭证文件传输失败，channel:{}, uid:{}, orderNo:{}",
                    lendRecord.getChannel(),
                    lendRecord.getUid(),
                    lendRecord.getOrderNo());
            throw new ApiBizException(SETTLE_CERT_TRANSFER_ERROR, "凭证文件同步失败");
        }
        return fileGwTransferResponseBO;
    }

    /**
     * 构建凭证同步业务对象
     *
     * @param detail     凭证详情
     * @param lendRecord 借款记录
     * @param filePath   文件路径
     * @return 凭证同步业务对象
     */
    private CertificateSyncBO buildCertificateSyncBO(CertificateDetailFile detail,
                                                      LendRecord lendRecord,
                                                      String filePath) {
        CertificateSyncBO certificateSyncBO = new CertificateSyncBO();
        certificateSyncBO.setUid(detail.getUid());
        certificateSyncBO.setOrderNo(lendRecord.getOrderNo());
        certificateSyncBO.setBank(lendRecord.getBank());
        certificateSyncBO.setCertificateType(detail.getCertificateType());
        certificateSyncBO.setFilePath(filePath);
        return certificateSyncBO;
    }

    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
    }

    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return certificateDetailFileMapper.batchInsertonDupkeyUpd((List<CertificateDetailFile>) buffList);
    }

}
