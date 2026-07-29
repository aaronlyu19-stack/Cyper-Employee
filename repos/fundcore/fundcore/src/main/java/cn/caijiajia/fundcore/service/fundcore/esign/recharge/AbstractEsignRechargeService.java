package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.AsynContractBo;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.fundcore.util.substitutor.FormatStrSubstitutor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * 协议回灌Service
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 6:06 下午
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractEsignRechargeService {

//    private static final String ESIGN_FORMAT = "FUNDCORE:ESIGN:RECHARGE:%s:%s:%s";

    @Resource(name = "fundcore")
    private RedisClient redisClient;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private IFileTransferService fileTransferService;
    @Autowired
    private ESignProducer eSignProducer;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private TransLogService transLogService;

    /**
     * 协议回灌
     *
     * @param orderNo
     * @param bank
     * @return
     */
    public boolean recharge(String orderNo, String bank, Date execDate) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> bankEsignInfos = eSignConfigAnalysisService.getRechargeInfo(bank, stageOrder.getAssetId());
        if (bankEsignInfos == null || bankEsignInfos.size() == 0) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
            return true;
        }

        // 判断协议是否已回灌完成
        List<EsignConfig.BankEsignInfo> unRechargedEsigns = bankEsignInfos.stream()
                // 筛选未回灌的合同
                .filter(bankEsignInfo -> !isEsignRechargeOk(bankEsignInfo.getTemplateCode(), orderNo, bank))
                .collect(toList());
        if (CollectionUtils.isEmpty(unRechargedEsigns)) {
            log.info("订单{}协议已回灌完成，无需再次回灌", orderNo);
            return true;
        }

        // 执行文件传输
        List<EsignSecondSign> rechargeMQParams = unRechargedEsigns.stream()
                .map(bankEsignInfo -> {
                    try {
                        // 执行文件传输，返回null则失败
                        FileTransferResultBo resultBo = transfer(bankEsignInfo, bank.split("\\.")[0], stageOrder, execDate);

                        //哈密银行解压文件包括两个
                        if (BankEnum.HAMIBANK.name().equals(bank)) {
                            String dstPath = resultBo.getDstPath();
                            StringBuilder builder = new StringBuilder(dstPath);
                            builder.append(stageOrder.getTransSerial());
                            StringBuilder filePath = "hmyh_bzjzyht".equals(bankEsignInfo.getTemplateCode()) ? builder.append("_005.pdf") : builder.append("_006.pdf");
                            resultBo.setDstPath(filePath.toString());
                        }

                        // 封装回灌消息
                        return resultBo == null ? null : EsignSecondSign.builder()
                                .bizSerial(orderNo)
                                .templateCode(bankEsignInfo.getTemplateCode())
                                .borrowerUid(stageOrder.getUid())
                                .bucketName(bucketName)
                                .filePath(resultBo.getDstPath())
                                .build();
                    } catch (Exception e) {
                        log.warn("执行文件传输失败", e);
                        return null;
                    }
                })
                .filter(x -> x != null && x.getFilePath() != null)
                .collect(toList());

        // 推送回灌消息
        rechargeMQParams.forEach(eSignProducer::sendEsignSecond);
        // esign返回成功前都为false
        return false;
    }

    /**
     * 合同回签是否已完成
     *
     * @param tmplCode
     * @param orderNo
     * @return
     */
    protected boolean isEsignRechargeOk(String tmplCode, String orderNo, String bank) {

        Map<String, List<String>> firstOrderRechargeBankTemplate = configs.getFirstOrderRechargeBankTemplate();
        if (!MapUtils.isEmpty(firstOrderRechargeBankTemplate)
                && firstOrderRechargeBankTemplate.containsKey(bank)) {
            StageOrder stageOrderByStageOrderNo = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrderByStageOrderNo.getUid()).bank(stageOrderByStageOrderNo.getFund())
                    .assetId(stageOrderByStageOrderNo.getAssetId()).build());
            if (!creditInfo.getRsv3().equals(stageOrderByStageOrderNo.getBizSerial())) {
                // 非第一笔订单
                if (firstOrderRechargeBankTemplate.get(bank).contains(tmplCode)) {
                    // 授信协议不需要再次回灌
                    return true;
                }
            }
        }

        List<ContractSignLog> csLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(orderNo, tmplCode);
        if (csLogs == null || csLogs.size() == 0) {
            ContractSignLog contractLog = new ContractSignLog();
            contractLog.setStageOrderNo(orderNo);
            contractLog.setContractType(tmplCode);
            contractLog.setContractStatus(ESignStateEnum.INIT.name());
            contractLog.setConrtactSignSuccessTime(new Date());
            contractLog.setFund(bank);
            contractSignLogService.insertSelective(contractLog);
            // 初始态，合同回签未完成
            return false;
        } else {
            if (csLogs.stream().anyMatch(csLog -> ESignStateEnum.SUCCESS.name().equals(csLog.getContractStatus()))) {
                return true;
            } else {
                return false;
//                String redisKey = String.format(ESIGN_FORMAT, bank, orderNo, tmplCode);
//                return canSkip(redisKey);
            }
        }
    }

//    /**
//     * 判断是否可以跳过
//     *
//     * @param redisKey
//     * @return
//     */
//    private boolean canSkip(String redisKey) {
//        try {
//            if (!redisClient.getRedisOps().hasKey(redisKey)) {
//                redisClient.getRedisOps().opsForValue().set(redisKey, "0", 1, TimeUnit.HOURS);
//            }
//            String curTimes = redisClient.getRedisOps().opsForValue().get(redisKey);
//            if (curTimes != null && Integer.parseInt(curTimes) > 10) {
////                redisClient.getRedisOps().delete(redisKey);
//                return true;
//            }
//            redisClient.getRedisOps().opsForValue().increment(redisKey, 1);
//            return false;
//        } catch (Exception e) {
//            log.warn("操作redis异常", e);
//            return false;
//        }
//    }

    public boolean recharge(AsynContractBo asynContractBo) {
        AtomicInteger atomicInteger = new AtomicInteger(0);
        asynContractBo.getFileDownLoadBos().forEach(bo -> {
            ContractSignLog contractSignLog = contractSignLogService.queryContractSignByOrderNOAndTemCode(bo.getBizSerial(), bo.getContractCode());
            if (contractSignLog == null) {
                ContractSignLog contractLog = new ContractSignLog();
                contractLog.setStageOrderNo(bo.getBizSerial());
                contractLog.setContractType(bo.getContractCode());
                contractLog.setContractStatus(ESignStateEnum.INIT.name());
                contractLog.setConrtactSignSuccessTime(new Date());
                contractLog.setFund(asynContractBo.getBank());
                contractSignLogService.insertSelective(contractLog);
                eSignProducer.sendEsignSecond(EsignSecondSign.builder()
                        .bizSerial(bo.getBizSerial())
                        .templateCode(bo.getContractCode())
                        .borrowerUid(asynContractBo.getLendForm().getUid())
                        .bucketName(bo.getBucketName())
                        .filePath(bo.getFilePath())
                        .build());
            } else {
                if (ESignStateEnum.SUCCESS.toString().equals(contractSignLog.getContractStatus())) {
                    atomicInteger.incrementAndGet();
                } else {
                    if (new DateTime(contractSignLog.getUpdatedAt()).plusDays(1).isBeforeNow()) {
                        log.warn("回灌超时重新回灌");
                        eSignProducer.sendEsignSecond(EsignSecondSign.builder()
                                .bizSerial(bo.getBizSerial())
                                .templateCode(bo.getContractCode())
                                .borrowerUid(asynContractBo.getLendForm().getUid())
                                .bucketName(bo.getBucketName())
                                .filePath(bo.getFilePath())
                                .build());
                        ContractSignLog contractLog = new ContractSignLog();
                        contractLog.setId(contractSignLog.getId());
                        contractLog.setContractStatus(ESignStateEnum.INIT.name());
                        contractSignLogService.updateByPrimaryKeySelective(contractLog);
                    }
                }
            }
        });
        if (Optional.of(asynContractBo.getFileDownLoadBos()).orElse(Lists.newArrayList()).size() == atomicInteger.get()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 执行文件传输
     *
     * @param bankEsignInfo
     * @param bank
     * @param order
     * @return
     */
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        // 执行文件传输
        String folderName = new StringBuilder().append("/").append(bank).append("/")
                .append(bankEsignInfo.getTemplateCode()).toString();
        String applyNo = order.getTransSerial();
        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());

        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(order.getUid());
        // 授信申请号
        exts.put("creditApplyNo", creditInfo != null ? creditInfo.getCreditNo() : applyNo);
        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("applyNo", applyNo);
        exts.put("folderName", folderName);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("idNo", userApplyInfoResp.getIdentificationNo());
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        if (BankEnum.ZJRCBANK.name().equals(bank)) {
            TransLog transLog = transLogService.selectLendLogByOrderNo(order.getStageOrderNo(), TransType.LEND.name());
            exts.put("lendDate", DateUtils.dateToString(transLog.getMerchDate(), DateStyle.YYYY_MM_DD));
        }
        if (BankEnum.HAIERCFC.name().equals(bank) || BankEnum.HAIERCASH.name().equals(bank)) {
            LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
            exts.put("applySeq", lendProcessParam.getCreditResult().getApplyNo());
        }
        if (BankEnum.HECFC.name().equals(bank)) {
            LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
            exts.put("fundLendApplyNo", lendProcessParam.getCreditResult().getApplyNo());
        }
        if (BankEnum.XZTRUST.name().equals(bank)) {
            //西藏信托-信托项目编号
            exts.put("projNo", configs.getFundAssetId().get(order.getAssetId()));
        }
        if (BankEnum.ZBANK.name().equals(bank)) {
            //众邦授信及用信协议存放在申请时间目录下
            exts.put("creditApplyTime", creditInfo.getCreditNo().substring(2, 10));
            exts.put("lendApplyTime", applyNo != null ? applyNo.substring(2, 10) : null);
        }
        if (BankEnum.HTBANK.name().equals(bank)) {
            BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(order.getBizSerial(), BizFlowStatus.SUCCESS);
            String contractNo = null;
            if (bfFlowInfo != null && StringUtils.isNotBlank(bfFlowInfo.getRequestParam())) {
                LendTransBo lendTransBo = JSONObject.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class);
                contractNo = lendTransBo.getLendProcess().getLendResult().getContractNo();
            } else {
                contractNo = order.getLoanReceiptNo();
            }
            exts.put("contractNo", contractNo);
        }
        if (BankEnum.ZYBANK.name().equals(bank)) {
            exts.put("creditApplyNo", creditInfo != null ? creditInfo.getRsv1() : "");
            exts.put("creditApplyTime", creditInfo != null ? Optional.ofNullable(creditInfo.getCreditAt()).map(creditAt -> DateUtils.dateToString(creditAt, DateStyle.YYYYMMDD)).orElse("").replace("-", "") : "");
        }

        if (bank.equals(BankEnum.ZAFR.name())) {
            exts.put("lendApplyTime", DateUtils.dateToString(order.getCreatedAt(), DateStyle.YYYYMMDD));
            exts.put("creditApplyNo", creditInfo != null ? creditInfo.getRsv1() : "");
            exts.put("creditApplyTime", creditInfo != null ? DateUtils.dateToString(creditInfo.getCreatedAt(), DateStyle.YYYYMMDD) : "");
        }

        if (BankEnum.SYXJ.name().equals(bank)) {
            exts.put("dbContractNo", Optional.ofNullable(order.getLoanReceiptNo()).map(loanNoStr -> loanNoStr.replaceFirst("HT", "WB")).orElse(""));
        }
        //众邦银行没有走授信申请的订单直接返回之前授信协议回灌地址
        if (creditInfo != null) {
            if (!order.getBizSerial().equals(creditInfo.getRsv3())) {
                if (bankEsignInfo.getUseOldEsign() != null && bankEsignInfo.getUseOldEsign()) {
                    String path = FormatStrSubstitutor.replaceFormat(bankEsignInfo.getDstPath(), exts);
                    return FileTransferResultBo.builder().dstPath(path).build();
                }
            }
        }

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
        if (resultBo == null || resultBo.getStatus() != StatusEnum.SUCCESS) {
            log.warn(String.format("订单%s二次签署文件下载%s失败", order.getStageOrderNo(), bankEsignInfo.getRechargeFileGwTransferId()));
            throw new CjjClientException(ErrorResponse.FTP_UPLOAD_FILE_ERR_CODE,
                    String.format("订单%s二次签署文件下载失败", order.getStageOrderNo()));
        }
        return resultBo;
    }

    public List<String> queryMissEsignStageOrderFromContractSignLog(Date date) {
        return contractSignLogService.queryInitLogsBeforeTime(date).stream().map(ContractSignLog::getStageOrderNo).collect(Collectors.toList());
    }
}
