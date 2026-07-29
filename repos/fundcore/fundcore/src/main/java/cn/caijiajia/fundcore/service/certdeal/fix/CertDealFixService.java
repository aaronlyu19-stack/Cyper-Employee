package cn.caijiajia.fundcore.service.certdeal.fix;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.HistoryCertFixReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransferTypeEnum;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.certdeal.CommonFileGwToS3CertImpl;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.compensationCert.certdeal
 * @BelongsProject: fundcore
 * @Description：凭证处理类
 * @date 3/22/23 4:45 PM
 * @Version 1.0
 */
@Service
@Slf4j
public class CertDealFixService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private CommonFileGwToS3CertImpl commonFileGwToS3Cert;


    @Autowired
    private CertDealBaseService certDealBaseService;


    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;


    public static final String LOAN_RECEIPT_NO = "${loanReceiptNo}";

    public static final String STAGE_ORDER_NO = "${stageOrderNo}";

    public static final String TRANS_SERIAL = "${transSerial}";

    public static final String BIZ_SERIAL = "${bizSerial}";

    public static final String STAGE_NO = "${stageNo}";

    public static final String BIZ_DATE = "${bizDate}";

    public static final String FUND_ACCOUNT_NO = "${fundAccountNo}";
    /**
     * 检查证书请求是否已存在
     *
     * 通过调用certDealBaseService的queryCertDataByOrderNO方法，根据订单号和证书类型查询证书数据信息
     * 如果查询结果不为null，则表明证书请求已存在
     *
     * @param req 包含订单号和证书类型的证书修复请求对象
     * @return 如果证书修复请求已存在返回true，否则返回false
     */
    private boolean checkExist(HistoryCertFixReq req) {
        CertDataInfo certDataInfo = certDealBaseService.queryCertDataByOrderNO(req.getOrderNo(), req.getCertType());
        return certDataInfo != null;
    }
    private boolean checkExist(HistoryCertFixReq req, Date bizDate) {
        CertDataInfo certDataInfo = certDealBaseService.queryCertDataByOrderNO(req.getOrderNo(), req.getCertType());
        return certDataInfo != null && certDataInfo.getUpdatedAt().after(bizDate);
    }

    /**
     * 处理结清凭证
     * 该方法根据外部证书数据和历史证书修复请求，处理结清凭证的逻辑
     * 主要包括检查结清凭证是否已存在，如果不存在则根据日期处理结清凭证
     *
     * @param certExternalData 外部证书数据，包含结清凭证路径等信息
     * @param req 历史证书修复请求，包含修复凭证所需的参数
     */
    public void dealSettleCert(CertExternalData certExternalData, HistoryCertFixReq req) {
        // 检查是否配置了结清凭证路径，如果没有配置则记录日志并返回
        if (StringUtils.isBlank(certExternalData.getSettleCertPath())) {
            log.warn("该资方未配置文件网关相关参数,{}", JSONObject.toJSONString(certExternalData));
            return;
        }
        // 检查结清凭证是否已存在，如果存在则记录日志并返回
        if (checkExist(req)) {
            log.info("已存在");
            return;
        }
        String settleCertPath = certExternalData.getSettleCertPath();
        String targetSettleCertPath = certExternalData.getTargetSettleCertPath();
        // 获取需要处理的结清数据
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(req.getOrderNo());
        // 如果订单的资金状态不是已结清，则直接返回
        if (!order.getFundStatus().equals(StageOrderStatus.PAY_OFF.name())) {
            return;
        }
        try {
            // 转换业务日期为指定格式
            String bizDateStr = DateUtils.convertDate(order.getFundRepayTime(), DateStyle.YYYYMMDD.getValue());
            // 根据日期处理结清凭证
            handSettleCertByDate(certExternalData, settleCertPath, targetSettleCertPath, order, bizDateStr);
            // 如果结清凭证仍然不存在，则再次尝试处理结清凭证
            if (!checkExist(req)) {
                handSettleCertByDate(certExternalData, settleCertPath, targetSettleCertPath, order, req.getBizDate());
            }

        } catch (Exception e) {
            log.warn("结清相关凭证处理失败,{}", JSON.toJSONString(order), e);
        }
    }
    /**
     * 根据日期处理结算证书
     * 该方法用于处理证书的结算操作，根据给定的日期和订单信息，将证书从一个位置转移到另一个位置
     *
     * @param certExternalData 证书外部数据对象，包含证书相关信息和操作参数
     * @param settleCertPath 结算证书的源路径
     * @param targetSettleCertPath 目标结算证书路径
     * @param order 订单对象，包含订单相关信息
     * @param bizDateStr 业务日期字符串，用于日期相关的操作
     */
    private void handSettleCertByDate(CertExternalData certExternalData, String settleCertPath, String targetSettleCertPath, StageOrder order, String bizDateStr) {
        try {
            // 合同号
            String loanReceiptNo = order.getLoanReceiptNo();
            String stageOrderNo = order.getStageOrderNo();
            String transSerial = order.getTransSerial();
            // 将业务日期字符串转换为日期对象
            certExternalData.setTargetDay(DateUtils.stringToDate(bizDateStr, DateStyle.YYYYMMDD));
            // 根据证书外部数据的转移类型，决定执行不同的逻辑
            if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                // 拼接放款凭证文件地址&新转存地址
                String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, "", "", bizDateStr, settleCertPath);
                String newIndexKey = buildTargetIndex(stageOrderNo, targetSettleCertPath);

                // 文件转存 s3->s3
                transferFile(order, CertTypeEnum.SETTLE.name(), certExternalData, indexKey, newIndexKey, null);
            } else {
                // 通过订单表时间加上diffBizDt
                DateTime compensateEndDate = new DateTime(order.getFundRepayTime()).withTimeAtStartOfDay();
                bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                // 通过fileGw直接转存  fw->s3
                String interfaceId = certExternalData.getSettleInterfaceId();
                List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.SETTLE.name());
                String settleUpAt = Objects.nonNull(order.getSettleUpAt()) ? DateUtils.convertDate(order.getSettleUpAt(), DateStyle.YYYYMMDD.getValue()) : "";
                commonFileGwToS3Cert.transferFileGw(order, loanReceiptNo, stageOrderNo, transSerial, "", interfaceId, bizDateStr, CertTypeEnum.SETTLE.name(), settleUpAt, useBankFileDate, settleCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
            }
        } catch (Exception e) {
            log.warn("结清凭证未查询到,{}",JSONObject.toJSONString(order),e);
        }
    }

    /**
     * 处理代偿凭证
     * 当代偿凭证路径为空时，记录警告日志并返回
     * 根据订单号获取阶段计划列表，如果没有相关计划，则返回
     * 找到阶段编号最大且资金偿还时间不为空的阶段计划
     * 如果已存在，则记录日志并返回
     * 根据业务日期处理保证金证书
     * 如果在指定日期未找到相关证书，则使用请求的业务日期再次尝试
     *
     * @param certExternalData 证书外部数据
     * @param req              历史证书修复请求
     */
    public void dealCompensationCert(CertExternalData certExternalData, HistoryCertFixReq req) {
        // 检查证书路径是否配置
        if (StringUtils.isBlank(certExternalData.getCompensationCertPath())) {
            log.warn("该资方未配置文件网关相关参数,{}", JSONObject.toJSONString(certExternalData));
            return;
        }
        // 获取分期计划列表
        List<StagePlan> stagePlanList = stagePlanService.listFundMarginPlan(StagePlanStatusEnum.PAY_OFF.name(), true, req.getOrderNo());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return;
        }
        // 获取最大分期编号
        Optional<Integer> maxStageNo = stagePlanList.stream().map(StagePlan::getStageNo).reduce(Integer::max);
        StagePlan stagePlan = stagePlanList.stream()
                .filter(v -> maxStageNo.get().equals(v.getStageNo()) && v.getFundRepaidTime() != null)
                .findFirst()
                .orElse(null);
        if (checkExist(req, stagePlan.getFundRepaidTime())) {
            log.info("已存在");
            return;

        }
        // 获取证书路径
        String compensationCertPath = certExternalData.getCompensationCertPath();
        String targetCompensationCertPath = certExternalData.getTargetCompensationCertPath();
        // 获取业务日期字符串
        String bizDateStr = DateUtils.convertDate(stagePlan.getFundRepaidTime(), DateStyle.YYYYMMDD.getValue());
        handMarginCertByBizDate(certExternalData, compensationCertPath, targetCompensationCertPath, stagePlan, bizDateStr);
        if (!checkExist(req, stagePlan.getFundRepaidTime())) {
            handMarginCertByBizDate(certExternalData, compensationCertPath, targetCompensationCertPath, stagePlan, req.getBizDate());
        }

    }


    /**
     * 根据业务日期处理代偿相关的凭证
     *
     * @param certExternalData 证书外部数据对象，包含代偿凭证的相关信息
     * @param compensationCertPath 原始代偿凭证文件路径
     * @param targetCompensationCertPath 目标代偿凭证文件路径
     * @param stagePlan 阶段计划对象，包含阶段计划的相关信息
     * @param bizDateStr 业务日期字符串，格式为yyyyMMdd
     */
    private void handMarginCertByBizDate(CertExternalData certExternalData, String compensationCertPath, String targetCompensationCertPath, StagePlan stagePlan, String bizDateStr) {
        try {
            // 获取合同号
            StageOrder stageOrder = stageOrderService.getLoanReceiptNoByOrderNo(stagePlan.getStageOrderNo());
            if (stageOrder == null) {
                throw new RuntimeException("订单号异常");
            }
            String loanReceiptNo = stageOrder.getLoanReceiptNo();
            String fundAccountNo = stageOrder.getFundAccountNo();
            String stageOrderNo = stagePlan.getStageOrderNo();
            String transSerial = stageOrder.getTransSerial();
            String stageNo = stagePlan.getStageNo().toString();
            certExternalData.setTargetDay(DateUtils.stringToDate(bizDateStr, DateStyle.YYYYMMDD));
            if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                // 拼接代偿凭证文件地址&新转存地址
                String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, stageNo, fundAccountNo, bizDateStr, compensationCertPath);
                String newIndexKey = buildTargetIndex(stageOrderNo + "_" + bizDateStr, targetCompensationCertPath);

                // 文件转存
                if (StringUtils.isNotBlank(indexKey) && StringUtils.isNotBlank(newIndexKey)) {
                    transferFile(stageOrder, CertTypeEnum.COMPENSATION.name(), certExternalData, indexKey, newIndexKey, String.valueOf(stagePlan.getStageNo()));
                }
            } else {
                // 通过订单表时间加上diffBizDt
                DateTime compensateEndDate = new DateTime(stagePlan.getFundRepaidTime()).withTimeAtStartOfDay();
                bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                // 通过fileGw直接转存
                String interfaceId = certExternalData.getCompensationInterfaceId();
                List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.COMPENSATION.name());
                commonFileGwToS3Cert.transferFileGw(stageOrder, loanReceiptNo, stageOrderNo, transSerial, stageNo, interfaceId, bizDateStr, CertTypeEnum.COMPENSATION.name(), "", useBankFileDate, compensationCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
            }
        } catch (Exception e) {
            log.warn("代偿相关凭证处理失败,{},{}", JSON.toJSONString(certExternalData), JSON.toJSONString(stagePlan), e);
        }
    }

    /**
     * 处理放款凭证
     *
     * 根据给定的证书外部数据和请求对象，处理放款凭证的存储路径
     * 如果已存在相同的请求，则直接返回而不进行处理
     *
     * @param certExternalData 证书外部数据，包含凭证路径等信息
     * @param req 历史凭证修复请求，用于检查凭证是否存在
     */
    public void dealLoanCert(CertExternalData certExternalData, HistoryCertFixReq req) {
        // 检查凭证是否已存在，如果存在则记录日志并返回
        if (checkExist(req)) {
            log.info("已存在");
            return;
        }

        String loanCertPath = certExternalData.getLoanCertPath();
        String targetLoanCertPath = certExternalData.getTargetLoanCertPath();
        // 获取需要处理的凭证数据
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getOrderNo());
        // 定义有效的订单状态列表
        List<String> orderStatus = Arrays.asList(StageOrderStatus.PAY_OFF.name(), StageOrderStatus.LENDING.name());
        // 如果订单信息为空或订单状态不在有效列表中，则直接返回
        if (stageOrder == null || !orderStatus.contains(stageOrder.getHbStatus())) {
            return;
        }
        // 检查是否提供了放款凭证路径，如果没有则记录警告日志并返回
        if (StringUtils.isBlank(certExternalData.getLoanCertPath())) {
            log.warn("该资方未配置文件网关相关参数,{}", JSONObject.toJSONString(certExternalData));
            return;
        }
        try {
            // 转换业务日期为指定格式
            String orderBizDateStr = DateUtils.convertDate(stageOrder.getBizDate(), DateStyle.YYYYMMDD.getValue());
            // 根据日期处理放款凭证
            handLoanCertByDate(certExternalData, loanCertPath, targetLoanCertPath, stageOrder, orderBizDateStr);
            // 如果凭证不存在，则再次尝试处理放款凭证，使用请求中的业务日期
            if (!checkExist(req)) {
                handLoanCertByDate(certExternalData, loanCertPath, targetLoanCertPath, stageOrder, req.getBizDate());
            }
        } catch (Exception e) {
            log.warn("放款相关凭证处理失败,{}", JSON.toJSONString(stageOrder), e);
        }
    }

    /**
     * 根据日期处理放款凭证
     *
     * @param certExternalData 外部数据证书对象，包含放款凭证的相关信息
     * @param loanCertPath 放款凭证的原始路径
     * @param targetLoanCertPath 放款凭证的目标路径
     * @param stageOrder 阶段订单对象，包含订单相关信息
     * @param bizDateStr 业务日期字符串，用于处理放款凭证
     */
    private void handLoanCertByDate(CertExternalData certExternalData, String loanCertPath, String targetLoanCertPath, StageOrder stageOrder, String bizDateStr) {
        try {
            // 合同号
            String loanReceiptNo = stageOrder.getLoanReceiptNo();
            String stageOrderNo = stageOrder.getStageOrderNo();
            String transSerial = stageOrder.getTransSerial();
            certExternalData.setTargetDay(DateUtils.stringToDate(bizDateStr, DateStyle.YYYYMMDD));
            // 根据转让类型处理放款凭证
            if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                // 拼接放款凭证文件地址&新转存地址
                String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, "", "", bizDateStr, loanCertPath);
                String newIndexKey = buildTargetIndex(stageOrderNo, targetLoanCertPath);

                // 文件转存 s3->s3
                transferFile(stageOrder, CertTypeEnum.LOAN.name(), certExternalData, indexKey, newIndexKey, null);
            } else {
                // 通过订单表时间加上diffBizDt
                DateTime compensateEndDate = new DateTime(stageOrder.getBizDate()).withTimeAtStartOfDay();
                bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                // 通过fileGw直接转存 放款凭证没有期数概念 fw->s3
                String interfaceId = certExternalData.getLoanInterfaceId();
                List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.LOAN.name());
                String settleUpAt = Objects.nonNull(stageOrder.getSettleUpAt()) ? DateUtils.convertDate(stageOrder.getSettleUpAt(), DateStyle.YYYYMMDD.getValue()) : "";
                commonFileGwToS3Cert.transferFileGw(stageOrder, loanReceiptNo, stageOrderNo, transSerial, "", interfaceId, bizDateStr, CertTypeEnum.LOAN.name(), settleUpAt, useBankFileDate, loanCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
            }
        } catch (Exception e) {
            log.warn("放款凭证未查询到,{}", JSONObject.toJSONString(stageOrder), e);
        }
    }

    /**
     * 构建凭证索引的源路径
     * 通过替换模板路径中的占位符为实际值，生成凭证文件的完整路径
     *
     * @param orderNo       订单编号
     * @param stageOrderNo  分期订单编号
     * @param transSerial   交易流水号
     * @param stageNo       期数
     * @param fundAccountNo 资金账户编号
     * @param certDay       凭证日期
     * @param path          模板路径
     * @return 替换后的完整凭证路径
     * @throws CjjClientException 如果文件路径不存在，则抛出此异常
     */
    private String buildSourceIndex(String orderNo, String stageOrderNo, String transSerial, String stageNo, String fundAccountNo, String certDay, String path) {
        // 替换模板路径中的占位符为实际值，生成凭证文件的完整路径
        String indexKey = path.replace(LOAN_RECEIPT_NO, orderNo)
                .replace(STAGE_ORDER_NO, stageOrderNo)
                .replace(TRANS_SERIAL, transSerial)
                .replace(STAGE_NO, stageNo)
                .replace(FUND_ACCOUNT_NO, Optional.ofNullable(fundAccountNo).orElse(""))
                .replace(BIZ_DATE, certDay);
        // 记录凭证文件的拼接路径日志
        log.info("CertDealFixService,凭证文件拼接路径:{},{}", orderNo, indexKey);
        // 检查凭证文件是否存在
        boolean fileContent = s3FileTransferService.isFileExist(indexKey);
        if (!fileContent) {
            log.warn("银行放款&代偿相关凭证处理,文件路径不存在,{}", indexKey);
            throw new CjjClientException(1001, "文件路径不存在");
        }
        // 返回替换后的完整凭证路径
        return indexKey;
    }

    /**
     * 构建放款凭证转存地址
     *
     * @param orderNo
     * @param path
     * @return
     */
    private String buildTargetIndex(String orderNo, String path) {
        return String.format(path, orderNo);
    }

    /**
     * 文件传输服务
     * 该方法负责将文件从一个位置转移到另一个位置，并记录相关信息到数据库
     * 主要用于处理证书文件的转移和信息存储
     *
     * @param stageOrder 包含阶段订单信息的对象，用于获取订单相关数据
     * @param type 证书类型，标识证书的种类
     * @param certExternalData 外部证书数据对象，包含银行代码和目标日期等信息
     * @param source 文件源路径，指定文件复制的起始位置
     * @param target 文件目标路径，指定文件复制的目的地
     * @param stageNo 阶段编号，用于标识处理阶段
     */
    public void transferFile(StageOrder stageOrder, String type, CertExternalData certExternalData, String source, String target, String stageNo) {
        // 文件转存
        // 将文件从源路径复制到目标路径，实现文件的转移
        s3Service.copyObject(bucketName, source, bucketName, target);

        // 数据落表
        // 构建证书数据信息对象并保存到数据库，记录文件转移和相关订单信息
        certDealBaseService.saveCertDataInfo(CertDataInfoBo.builder()
                .uid(stageOrder.getUid())
                .bankFileDate(DateUtils.convertDate(certExternalData.getTargetDay(), DateStyle.YYYYMMDD.getValue()))
                .certType(type)
                .bankCode(certExternalData.getBank())
                .bankName(BankEnum.valueOf(certExternalData.getBank()).getBankName())
                .orderNo(stageOrder.getStageOrderNo())
                .sourceOssIndex(source)
                .targetOssIndex(target)
                .bucketName(bucketName)
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .pullStatus(StatusEnum.SUCCESS.name())
                .rsv2(stageNo)
                .build(), StringUtils.EMPTY);
    }


}
