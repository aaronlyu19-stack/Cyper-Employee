package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static java.util.stream.Collectors.toList;


/**
 * @author GengZhuozhuo
 * @date 2019-07-29
 */
@Slf4j
@Service
public class AibankESignRechargeService {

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
    private S3Service s3Service;
    @Autowired
    private ContractSignLogService contractSignLogService;

    /**
     * 借款额度合同模版code
     */
    private static final String JKEDHT_TEMPLATE_CODE = "aibank_jkedht";

    private static final int HALF_HOUR = 30;

    /**
     * 协议回灌
     *
     * @param orderNo
     * @param bank
     * @return
     */
    public boolean recharge(String orderNo, String bank, Date execDate) {
        log.info("百信协议回灌业务逻辑开始处理,orderNo:{},bank:{},execDate:{}",orderNo,bank,execDate);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        log.info("百信协议回灌ASSETID的值为:{}",stageOrder.getAssetId());
        // 根据资方和ASSETID判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> bankEsignInfos = eSignConfigAnalysisService.getRechargeInfo(bank,stageOrder.getAssetId());
        log.info("订单:{},需要回灌的协议有:{}条",orderNo,bankEsignInfos.size());
        if (bankEsignInfos.size() == 0) {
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

                        List<String> templeCodes = null;
                        Map<String, List<String>> firstOrderRechargeBankTemplate = configs.getFirstOrderRechargeBankTemplate();
                        if (!MapUtils.isEmpty(firstOrderRechargeBankTemplate)
                                && firstOrderRechargeBankTemplate.containsKey(bank)) {
                            // 只需要回灌一次的协议文件
                            templeCodes = firstOrderRechargeBankTemplate.get(bank);
                        }

                        if (CollectionUtils.isNotEmpty(templeCodes)
                                && templeCodes.contains(bankEsignInfo.getTemplateCode())) {
                            // 只需要回灌一次的协议文件
                            // \"bucketName\":\"bankgateway-sit\",\"filePath\":\"AIBANK/aibank_jkedht/aicr201907260000000000070_JKEDHT.pdf\"
                            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                                    .assetId(stageOrder.getAssetId()).build());
                            StringBuilder filePath = new StringBuilder("AIBANK/aibank_jkedht/")
                                    .append(creditInfo.getRsv1())
                                    .append("_JKEDHT")
                                    .append(".pdf");

                            if (s3Service.doesObjectExist(bucketName, filePath.toString())) {
                                // 授信协议回灌，封装回灌消息
                                return EsignSecondSign.builder()
                                        .bizSerial(orderNo)
                                        .templateCode(bankEsignInfo.getTemplateCode())
                                        .borrowerUid(stageOrder.getUid())
                                        .bucketName(bucketName)
                                        .filePath(filePath.toString())
                                        .build();
                            }
                            log.warn("Recharge contract file fail, bank={},bucketName={}, filePath={}, orderNo={} file not exist", bank, bucketName, filePath.toString(), orderNo);
                            return null;
                        }
                        // 执行文件传输，返回null则失败
                        FileTransferResultBo resultBo = null;
                        DateTime dateTime = new DateTime(execDate);

                        int retrieveDate = 1;
                        while (dateTime.isBeforeNow()) {
                            // 向后遍历日期目录直到到当前日期终止
                            if(retrieveDate > 10) {
                                log.info("aibank protocol retrieval 10 days!");
                                break;
                            }
                            resultBo = transfer(bankEsignInfo, bank, stageOrder, dateTime.toDate());
                            if (resultBo != null
                                    && StatusEnum.SUCCESS.compareTo(resultBo.getStatus()) == 0) {
                                break;
                            }

                            dateTime = dateTime.plusDays(1);

                            retrieveDate = retrieveDate + 1;
                        }

                        if (resultBo == null || StatusEnum.SUCCESS.compareTo(resultBo.getStatus()) != 0) {
                            // 文件传输失败
                            return null;
                        }
                        // 封装回灌消息
                        return EsignSecondSign.builder()
                                .bizSerial(orderNo)
                                .templateCode(bankEsignInfo.getTemplateCode())
                                .borrowerUid(stageOrder.getUid())
                                .bucketName(bucketName)
                                .filePath(resultBo.getDstPath())
                                .build();
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                //.filter(esignSecondSign -> isMoreThanHalfHour(esignSecondSign))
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
    private boolean isEsignRechargeOk(String tmplCode, String orderNo, String bank) {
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
            }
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
    private FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        // 执行文件传输
        String folderName = new StringBuilder().append("/").append(bank).append("/")
                .append(bankEsignInfo.getTemplateCode()).toString();
        String applyNo = order.getTransSerial();
        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        // 授信申请号
        exts.put("creditApplyNo", creditInfo.getCreditNo());
        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("applyNo", applyNo);
        exts.put("folderName", folderName);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
        if (resultBo == null || resultBo.getStatus() != StatusEnum.SUCCESS) {
            log.warn("execDate={},订单{}二次签署文件下载{}失败", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD), order.getStageOrderNo(), bankEsignInfo.getRechargeFileGwTransferId());
        }

        return resultBo;
    }
}
