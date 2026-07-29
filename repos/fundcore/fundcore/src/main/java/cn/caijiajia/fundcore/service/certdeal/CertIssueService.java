package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.bankgateway.common.bo.cert.*;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CertBatchUploadResultMsg;
import cn.caijiajia.bizgwconfig.common.resp.BizgwFileResourceResp;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.constant.mq.RabbitProducerConstants;
import cn.caijiajia.fundcore.enums.CertIssueStatusEnum;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CertConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertIssueDetails;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.bizgwconfig.FilegwInterfaceFeignClient;
import cn.caijiajia.fundcore.mapper.CertIssueDetailsMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.certdeal.data.CertIssueDetailsService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.AmountUtil;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.certdeal.CertDealBaseService.*;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.service.certdeal
 * @BelongsProject: fundcore
 * @Description：证明开具处理类
 * @date 4/20/23 2:43 PM
 * @Version 1.0
 */
@Service
@Slf4j
public class CertIssueService {

    @Autowired
    private CertDataInfoService certDataInfoService;

    @Autowired
    private CertIssueDetailsService certIssueDetailsService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private Configs configs;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private CertIssueDetailsMapper certIssueDetailsMapper;

    @Resource(name = "rabbitTemplate")
    protected CjjRabbitTemplate rabbitTemplate;

    @Resource
    private FilegwInterfaceFeignClient filegwInterfaceFeignClient;

    @Resource
    private FilegwFeignClient filegwFeignClient;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    /**
     * 证明开具明细查询
     *
     * @param issueDetailsReq
     * @return
     */
    public IssueDetailsResp certIssueDetails(IssueDetailsReq issueDetailsReq) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(issueDetailsReq.getBankCode());
            // 根据条件分页查询数据
            List<CertIssueDetails> certDataInfoList = certIssueDetailsService.queryCertIssueDetails(issueDetailsReq);
            PageInfo<CertIssueDetails> pageInfo = new PageInfo<>(certDataInfoList);
            // 组装结果
            PageInfo<IssueDetailsResp.CertIssueInfo> certIssueInfoPageInfo = new PageInfo<>(buildIssueDetails(certDataInfoList));
            List<IssueDetailsResp.CertIssueInfo> certIssueDetails = certIssueInfoPageInfo.getList();
            long successNum = 0;
            long failedNum = 0;
            long processingNum = 0;
            if (CollectionUtils.isNotEmpty(certIssueDetails)) {
                List<CertIssueDetails> allCertDataInfoList = certIssueDetailsService.queryCertIssueDetailsAll(issueDetailsReq);
                successNum = allCertDataInfoList.stream().filter(certIssueInfo -> CertIssueStatusEnum.SUCCESS.name().equals(certIssueInfo.getIssueStatus())).count();
                failedNum = allCertDataInfoList.stream().filter(certIssueInfo -> CertIssueStatusEnum.FAILED.name().equals(certIssueInfo.getIssueStatus())).count();
                processingNum = allCertDataInfoList.stream().filter(certIssueInfo -> CertIssueStatusEnum.INIT.name().equals(certIssueInfo.getIssueStatus())).count();
            }

            return IssueDetailsResp.builder()
                    .total(pageInfo.getTotal())
                    // 不可能超过int，强转
                    .successNum((int) successNum)
                    .failedNum((int) failedNum)
                    .processingNum((int) processingNum)
                    .certIssueDetails(certIssueDetails)
                    .build();
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    /**
     * 文件批次明细查询
     *
     * @param bankCode
     * @param batchNo
     * @return
     */
    public List<IssueDetailsResp.CertIssueInfo> certIssueDetails(String bankCode, String batchNo) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bankCode);

            // 根据条件查询数据
            List<CertIssueDetails> certIssueDetails = certIssueDetailsService.queryCertIssueDetailsByBatchNo(batchNo);

            // 数据组装
            List<IssueDetailsResp.CertIssueInfo> certIssueInfoList = Lists.newArrayList();
            if (CollectionUtils.isEmpty(certIssueDetails)) {
                return certIssueInfoList;
            } else {
                certIssueDetails.forEach(certDataInfo -> buildCertIssueInfoList(certIssueInfoList, certDataInfo));
                return certIssueInfoList;
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 证明开具信息初始化
     *
     * @param issueInfoInsertReq
     */
    public void initCertIssueInfo(IssueInfoInsertReq issueInfoInsertReq) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(issueInfoInsertReq.getBankCode());
            // 根据订单号+批次查询凭证信息表中信息，没有则新增，否则疏忽重复，不处理
            List<CertIssueDetails> certIssueDetails = certIssueDetailsService.queryCertDataInfoByOrderNo(issueInfoInsertReq);
            if (CollectionUtils.isEmpty(certIssueDetails)) {
                // 插入数据
                certIssueDetailsService.initCertIssueInfo(issueInfoInsertReq);
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


    /**
     * 文件开具处理
     *
     * @param certDealReq
     * @return
     */
    public CertDealResp certDeal(CertDealReq certDealReq) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certDealReq.getBankCode());


            // 查询需要处理的文件信息
            List<CertIssueDetails> needDealCertIssueDetailsList = certIssueDetailsService.queryCertIssueDetailsByBatchNo(certDealReq.getBatchNo(), Arrays.asList(CertIssueStatusEnum.INIT.name()));
            if (CollectionUtils.isEmpty(needDealCertIssueDetailsList)) {
                return CertDealResp.builder()
                        .issueStatus(CertIssueStatusEnum.SUCCESS.name())
                        .totalNum(0)
                        .successNum(0)
                        .build();
            }

            // 处理文件
            needDealCertIssueDetailsList.parallelStream().forEach(certIssueDetails -> {
                DbKeyThreadlocalStore.setBankThreadLocal(certDealReq.getBankCode());
                try {
                    // 查询凭证数据信息表
                    List<CertDataInfo> certDataInfoList = certDataInfoService.queryCertDataInfo(certIssueDetails.getCertType(), certIssueDetails.getOrderNo());
                    if (CollectionUtils.isNotEmpty(certDataInfoList)) {
                        // 数据处理&分析
                        handleData(certIssueDetails, certDataInfoList);
                    } else {
                        // 文件未拉取到，需分析原因
                        certIssueFailAnalysis(certIssueDetails);
                    }
                } catch (Exception e) {
                    log.warn("凭证开具数据处理失败,{}", JSON.toJSONString(certIssueDetails), e);
                }
            });

            // 查询该批次所有订单数量
            int totalNum = certIssueDetailsService.countIssueDataByBatchNo(certDealReq.getBatchNo());

            // 查询该批次已处理完成订单数量
            List<CertIssueDetails> successCertDataInfoList = certIssueDetailsService.queryCertIssueDetailsByBatchNo(certDealReq.getBatchNo(), Arrays.asList(CertIssueStatusEnum.SUCCESS.name(), CertIssueStatusEnum.FAILED.name()));
            int successNum = successCertDataInfoList.size();
            String issueStatus = CertIssueStatusEnum.SUCCESS.name();
            if (totalNum == 0) {
                issueStatus = CertIssueStatusEnum.FAILED.name();
            } else if (totalNum != successNum) {
                issueStatus = CertIssueStatusEnum.PART_SUCCESS.name();
            }
            return CertDealResp.builder()
                    .issueStatus(issueStatus)
                    .totalNum(totalNum)
                    .successNum(successNum)
                    .build();
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 数据处理
     *
     * @param certIssueDetails
     * @param certDataInfoList
     */
    private void handleData(CertIssueDetails certIssueDetails, List<CertDataInfo> certDataInfoList) {
        if (CertTypeEnum.LOAN.name().equals(certIssueDetails.getCertType())) {
            CertDataInfo certDataInfo = certDataInfoList.get(0);
            if (StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
                // 目标路径不为空说明处理成功，更新表数据&计数+1
                certIssueDetailsService.updateCertIssueInfo(certIssueDetails, certDataInfo, CertIssueStatusEnum.SUCCESS.name());
            } else {
                // 目标路径为空，说明文件未拉取到，需分析原因
                certIssueFailAnalysis(certIssueDetails);
            }
        } else if (CertTypeEnum.COMPENSATION.name().equals(certIssueDetails.getCertType())) {
            List<CertDataInfo> targetCertDataInfoList = certDataInfoList.stream().filter(certDataInfo -> StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(targetCertDataInfoList)) {
                // 目标路径为空，说明文件未拉取到，需分析原因
                certIssueFailAnalysis(certIssueDetails);
            } else {
                // 代偿可能会有多张凭证，多张的话一起落表
                targetCertDataInfoList.forEach(certDataInfo -> {
                    insertOrUpdate(certDataInfo, certIssueDetails);
                });
            }
        }
    }

    /**
     * 对当前证明开具信息更新，或者插入
     *
     * @param certDataInfo
     * @param certIssueDetails
     */
    private void insertOrUpdate(CertDataInfo certDataInfo, CertIssueDetails certIssueDetails) {
        if (StringUtils.isBlank(certIssueDetails.getTargetOssIndex())) {
            certIssueDetailsService.updateCertIssueInfo(certIssueDetails, certDataInfo, CertIssueStatusEnum.SUCCESS.name());
        } else {
            // 数据插入
            certIssueDetails.setIssueStatus(CertIssueStatusEnum.SUCCESS.name());
            certIssueDetails.setIssueTime(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
            certIssueDetails.setTargetOssIndex(certDataInfo.getTargetOssIndex());
            certIssueDetails.setUid(certDataInfo.getUid());
            certIssueDetails.setId(null);
            certIssueDetails.setFailDesc(null);
            certIssueDetailsService.insertCertIssueDetails(certIssueDetails);
        }
    }


    /**
     * @param certDealReq
     */
    public void batchDeleteCert(CertDealReq certDealReq) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certDealReq.getBankCode());

            // 查询需要处理的文件信息
            List<CertIssueDetails> certDataInfoList = certIssueDetailsService.queryCertIssueDetailsByBatchNo(certDealReq.getBatchNo());
            if (CollectionUtils.isEmpty(certDataInfoList)) {
                return;
            }
            // 数据校验，只有全初始化状态才能删除
            boolean statusCheck = certDataInfoList.stream().anyMatch(certDataInfo -> !CertIssueStatusEnum.INIT.name().equals(certDataInfo.getIssueStatus()));
            if (statusCheck) {
                throw new CjjClientException(ErrorResponse.CERT_ISSUE_STATUS_NOT_ALLOW_DELETE_CODE, ErrorResponse.CERT_ISSUE_STATUS_NOT_ALLOW_DELETE_MSG);
            }
            // 文件删除处理
            certIssueDetailsService.deleteCertIssueDetails(certDealReq.getBatchNo());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


    /**
     * 文件未拉取到数据分析
     *
     * @param certDataInfo
     */
    private void certIssueFailAnalysis(CertIssueDetails certDataInfo) {
        String orderNo = certDataInfo.getOrderNo();
        String certType = certDataInfo.getCertType();
        // 订单存在校验
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (Objects.isNull(stageOrder)) {
            certIssueDetailsService.updateCertIssueInfoStatus(certDataInfo, CertConstant.CERT_ORDER_NOT_FOUND, CertIssueStatusEnum.FAILED.name());
            return;
        }

        // 判断源路径上源文件是否存在
        boolean judgeTargetSourceFile = false;
        List<String> supportHitBanks = configs.getCertHandlerBanksBo().getCommonHandler();
        if (CertTypeEnum.COMPENSATION.name().equals(certType)) {
            List<StagePlan> stagePlans = stagePlanService.listFundMarginPlan(StagePlanStatusEnum.PAY_OFF.name(), true, orderNo);
            if (CollectionUtils.isEmpty(stagePlans)) {
                certIssueDetailsService.updateCertIssueInfoStatus(certDataInfo, CertConstant.COMPENSATION_CERT_ORDER_PAY_OFF_NOT_FOUND, CertIssueStatusEnum.FAILED.name());
                return;
            }
            if (supportHitBanks.contains(certDataInfo.getBankCode())) {
                StagePlan stagePlan = stagePlans.get(0);
                String fileDate = DateUtils.convertDate(stagePlan.getFundRepaidTime(), DateStyle.YYYYMMDD.getValue());
                StageOrder orderInfo = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
                CertExternalData certExternalData = configs.getCertExternalDataMap().get(certDataInfo.getBankCode());
                judgeTargetSourceFile = buildSourceIndex(orderInfo.getLoanReceiptNo(), orderInfo.getStageOrderNo(), orderInfo.getTransSerial(), String.valueOf(stagePlan.getStageNo()), fileDate, certExternalData.getCompensationCertPath());
            }
        } else if (CertTypeEnum.LOAN.name().equals(certType) && supportHitBanks.contains(certDataInfo.getBankCode())) {
            if (!StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                certIssueDetailsService.updateCertIssueInfoStatus(certDataInfo, CertConstant.LOAN_CERT_ORDER_PAY_OFF_NOT_FOUND, CertIssueStatusEnum.FAILED.name());
                return;
            }
            String fileDate = DateUtils.convertDate(stageOrder.getBizDate(), DateStyle.YYYYMMDD.getValue());
            CertExternalData certExternalData = configs.getCertExternalDataMap().get(certDataInfo.getBankCode());
            judgeTargetSourceFile = buildSourceIndex(stageOrder.getLoanReceiptNo(), stageOrder.getStageOrderNo(), stageOrder.getTransSerial(), "", fileDate, certExternalData.getLoanCertPath());
        }
        if (judgeTargetSourceFile) {
            // 内部未处理，不定义为失败，等后续处理完成接着执行
            certIssueDetailsService.updateCertIssueInfoStatus(certDataInfo, CertConstant.INNER_CERT_FILE_NOT_DEAL, CertIssueStatusEnum.INIT.name());
            return;
        } else {
            certIssueDetailsService.updateCertIssueInfoStatus(certDataInfo, CertConstant.ASSET_CERT_FILE_NOT_UPLOAD, CertIssueStatusEnum.FAILED.name());
            return;
        }
    }

    /**
     * 拼接代偿文件地址
     *
     * @param orderNo
     * @return
     */
    private boolean buildSourceIndex(String orderNo, String stageOrderNo, String transSerial, String stageNo, String certDay, String path) {
        try {
            String indexKey = path.replace(LOAN_RECEIPT_NO, orderNo)
                    .replace(STAGE_ORDER_NO, stageOrderNo)
                    .replace(TRANS_SERIAL, transSerial)
                    .replace(STAGE_NO, stageNo)
                    .replace(BIZ_DATE, certDay);
            log.info("凭证开具代偿凭证文件拼接路径:{},{}", orderNo, indexKey);
            return s3FileTransferService.isFileExist(indexKey);
        } catch (Exception e) {
            log.warn("凭证开具代偿凭证文件拼接路径异常", e);
            return false;
        }
    }

    /**
     * 构建凭证开具详情信息
     *
     * @param certDataInfoList
     * @return
     */
    private List<IssueDetailsResp.CertIssueInfo> buildIssueDetails(List<CertIssueDetails> certDataInfoList) {

        List<IssueDetailsResp.CertIssueInfo> certIssueInfos = Lists.newArrayList();
        if (CollectionUtils.isEmpty(certDataInfoList)) {
            return certIssueInfos;
        }
        certDataInfoList.forEach(certDataInfo -> buildCertIssueInfoList(certIssueInfos, certDataInfo));
        return certIssueInfos;
    }


    private void buildCertIssueInfoList(List<IssueDetailsResp.CertIssueInfo> certIssueInfoList, CertIssueDetails certIssueDetails) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(certIssueDetails.getOrderNo());
        String fileIndex = "";
        String bucketName = "";
        if (StringUtils.isNotBlank(certIssueDetails.getTargetOssIndex())) {
            fileIndex = certIssueDetails.getTargetOssIndex().startsWith("/") ? certIssueDetails.getTargetOssIndex().substring(1) : certIssueDetails.getTargetOssIndex();
            // 获取存储桶信息
            List<CertDataInfo> certDataInfoList = certDataInfoService.queryCertDataInfo(certIssueDetails.getCertType(), certIssueDetails.getOrderNo());
            bucketName = CollectionUtils.isNotEmpty(certDataInfoList) && StringUtils.isNotBlank(certDataInfoList.get(0).getBucketName()) ? certDataInfoList.get(0).getBucketName() : bucketName;
        }
        certIssueInfoList.add(IssueDetailsResp.CertIssueInfo.builder()
                .uid(certIssueDetails.getUid())
                .bankName(certIssueDetails.getBankName())
                .bucketName(bucketName)
                .fileIndex(fileIndex)
                .assetBank(certIssueDetails.getBankCode())
                .certType(certIssueDetails.getCertType())
                .certTypeName(CertTypeEnum.valueOf(certIssueDetails.getCertType()).getDesc())
                .issueStatus(certIssueDetails.getIssueStatus())
                .issueStatusDesc(CertIssueStatusEnum.valueOf(certIssueDetails.getIssueStatus()).getDesc())
                .issueTime(certIssueDetails.getIssueTime())
                .lendAmt(Objects.isNull(stageOrder) ? "" : String.valueOf(AmountUtil.fenToYuan(stageOrder.getAmount())))
                .loanReceiptNo(Objects.isNull(stageOrder) ? "" : stageOrder.getLoanReceiptNo())
                .orderNo(certIssueDetails.getOrderNo())
                .stage(Objects.isNull(stageOrder) ? null : stageOrder.getTotalStage())
                .uploadStatus(StringUtils.isNotBlank(certIssueDetails.getUploadStatus()) ? CertIssueStatusEnum.valueOf(certIssueDetails.getUploadStatus()).getDesc() : "")
                .uploadTime(certIssueDetails.getUploadTime())
                .failDesc(certIssueDetails.getFailDesc())
                .createdAt(DateUtils.dateToString(certIssueDetails.getCreatedAt(), DateStyle.YYYY_MM_DD_HH_MM_SS))
                .build());
    }

    /**
     * 证明重推,将批次处理状态重置为init
     *
     * @param batchNo
     */
    public void retryIssue(String batchNo, String bankCode) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bankCode);
            certIssueDetailsService.updateRetryIssueStatus(batchNo);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 证明上送（先初始化状态，后续通过job进行）
     *
     * @param certUploadReq
     */
    public void certUpload(CertUploadReq certUploadReq) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certUploadReq.getBankCode());
            // 查询开具信息
            List<CertIssueDetails> certIssueDetails = certIssueDetailsService.queryCertIssueDetailsByBatchNoAndStatus(certUploadReq.getBatchNo(), CertIssueStatusEnum.SUCCESS.name());

            if (CollectionUtils.isEmpty(certIssueDetails)) {
                // 发送处理完成消息-详情为空定义为上送处理失败
                sendCertBatchUploadResultMsg(CertBatchUploadResultMsg.builder()
                        .batchNo(certUploadReq.getBatchNo())
                        .totalNum(0)
                        .uploadResult(CertIssueStatusEnum.FAILED.name())
                        .successNum(0)
                        .build());
                throw new CjjClientException(ErrorResponse.CERT_UPLOAD_NOT_EXIST_CODE, ErrorResponse.CERT_UPLOAD_NOT_EXIST_MSG);
            }
            int total = certIssueDetails.size();
            AtomicInteger successNum = new AtomicInteger(0);
            AtomicInteger failedNum = new AtomicInteger(0);
            //  查询上送渠道信息
            BizgwFileResourceResp bizgwFileResourceResp = filegwInterfaceFeignClient.getOne(certUploadReq.getUploadChannel(), null, false);
            if (Objects.isNull(bizgwFileResourceResp) || Objects.isNull(bizgwFileResourceResp.getProperties())) {
                // 发送处理完成消息-详情为空定义为上送处理失败
                sendCertBatchUploadResultMsg(CertBatchUploadResultMsg.builder()
                        .batchNo(certUploadReq.getBatchNo())
                        .totalNum(0)
                        .uploadResult(CertIssueStatusEnum.FAILED.name())
                        .successNum(0)
                        .build());
                throw new CjjClientException(ErrorResponse.CERT_UPLOAD_CHANNEL_NOT_EXIST_CODE, ErrorResponse.CERT_UPLOAD_CHANNEL_NOT_EXIST_MSG);
            }

            // 上送处理
            certIssueDetails.stream().forEach(issueDetails -> {
                String uploadStatus;
                try {
                    // 进行文件上送
                    FileGwTransferReq fileGwTransferReq = new FileGwTransferReq();
                    fileGwTransferReq.setBizSerial(UUID.randomUUID().toString());
                    fileGwTransferReq.setInterfaceId(bizgwFileResourceResp.getFileResourceId());
                    fileGwTransferReq.setSrcPath(issueDetails.getTargetOssIndex());
                    Map<String, Object> extField = Maps.newHashMap();
                    extField.put("orderNo", issueDetails.getOrderNo());
                    fileGwTransferReq.setExtField(extField);
                    FileGwTransferResp fileGwTransferResp = filegwFeignClient.transfer(fileGwTransferReq);
                    if (Objects.nonNull(fileGwTransferResp) && "2000".equals(fileGwTransferResp.getCode())) {
                        uploadStatus = CertIssueStatusEnum.SUCCESS.name();
                    } else {
                        uploadStatus = CertIssueStatusEnum.FAILED.name();
                    }
                } catch (Exception e) {
                    log.warn("文件上送失败:{}", JSON.toJSONString(issueDetails), e);
                    uploadStatus = CertIssueStatusEnum.FAILED.name();
                }

                // 上送结果
                if (CertIssueStatusEnum.SUCCESS.name().equals(uploadStatus)) {
                    successNum.addAndGet(1);
                    issueDetails.setUploadTime(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM));
                } else {
                    failedNum.addAndGet(1);
                }
                // 更新表数据
                issueDetails.setUploadStatus(uploadStatus);
                issueDetails.setUpdatedAt(new Date());
                log.info("上送完毕，数据更新：{}", JSON.toJSONString(issueDetails));
                certIssueDetailsMapper.updateByPrimaryKeySelective(issueDetails);
            });
            String certBatchUploadStatus = CertIssueStatusEnum.PROCESSING.name();
            if (total == successNum.get()) {
                // 上送成功数=总数
                certBatchUploadStatus = CertIssueStatusEnum.SUCCESS.name();
            } else if (total == failedNum.get()) {
                // 上送失败数=总数
                certBatchUploadStatus = CertIssueStatusEnum.FAILED.name();
            }
            // 发送上送结果消息
            sendCertBatchUploadResultMsg(CertBatchUploadResultMsg.builder()
                    .batchNo(certUploadReq.getBatchNo())
                    .totalNum(total)
                    .uploadResult(certBatchUploadStatus)
                    .successNum(successNum.get())
                    .build());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 发送上送结果消息
     *
     * @param certBatchUploadResultMsg
     */
    private void sendCertBatchUploadResultMsg(CertBatchUploadResultMsg certBatchUploadResultMsg) {
        rabbitTemplate.convertAndSend(RabbitProducerConstants.EXCHANGE_FUNDCORE_CERT_BATCH_UPLOAD_RESULT_MSG, null, certBatchUploadResultMsg);
    }

    public void retryIssueByOrders(CertRetryOdersReq certRetryOdersReq) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certRetryOdersReq.getBankCode());
            certIssueDetailsService.updateRetryIssueStatus(certRetryOdersReq.getBatchNo(), certRetryOdersReq.getRetryOrders());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 凭证查询
     *
     * @param certQueryReq
     */
    public CertQueryResp certQuery(CertQueryReq certQueryReq) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certQueryReq.getBankCode());
            List<CertDataInfo> certDataInfoList = certDataInfoService.queryCertDataInfo(certQueryReq.getCertType(), certQueryReq.getStageOrderNo());
            if (CollectionUtils.isNotEmpty(certDataInfoList)) {
                String bucketName;
                if (MapUtil.isNotEmpty(configs.getCertBucketMapping()) && StringUtils.isNotBlank(configs.getCertBucketMapping().get(certQueryReq.getBankCode()))) {
                    bucketName = configs.getCertBucketMapping().get(certQueryReq.getBankCode());
                } else {
                    bucketName = "lattebank-bankgateway-prod";
                }
                List<CertQueryResp.CertDataInfo> certQueryRespList = certDataInfoList.stream().map(item -> CertQueryResp.CertDataInfo.builder()
                                .certFileName(StringUtils.isNotBlank(item.getTargetOssIndex()) ? item.getTargetOssIndex().substring(item.getTargetOssIndex().lastIndexOf("/") + 1) : StringUtils.EMPTY)
                                .bucketName(bucketName)
                                .targetOssUrl(item.getTargetOssIndex())
                                .rechargeTime(item.getUpdatedAt())
                                .build())
                        .collect(Collectors.toList());
                return CertQueryResp.builder().certType(certQueryReq.getCertType()).stageOrderNo(certQueryReq.getStageOrderNo()).uid(certQueryReq.getUid()).certQueryRespList(certQueryRespList).build();
            }
            return CertQueryResp.builder().build();
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
