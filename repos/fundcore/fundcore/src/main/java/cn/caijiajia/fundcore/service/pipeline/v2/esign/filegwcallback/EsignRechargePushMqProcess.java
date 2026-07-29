package cn.caijiajia.fundcore.service.pipeline.v2.esign.filegwcallback;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.filegw.common.constant.ConstantVar.FILE_GW_FILENAMES;

@Slf4j
@Service
public class EsignRechargePushMqProcess extends AutoNameProcess<FileGwNotifyReq> {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private Configs configs;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private ContractFeignClient contractFeignClient;
    private static final int HALF_HOUR = 30;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileGwNotifyReq> context, FileGwNotifyReq fileGwNotifyReq) {

        try {
            Map<String, Object> exts = fileGwNotifyReq.getExtField();
            List<String> fileNames = (List<String>) exts.get(FILE_GW_FILENAMES);
            List<ContractSignLog> contractSignLogs = null;
            String bizSerial = null;
            String borrowerUid = null;
            if (!CollectionUtils.isEmpty(fileNames)) {
                //环节
                String sumitLink = (String) exts.get("submit_link");
                if (sumitLink.equals("05")) {
                    //扣款合同
                    String idNo = (String) exts.get("id_no");
                    ValidationLog validationLog = getValidationLogByIdNo(idNo);
                    log.info("查询到订单 idNo:{}, validationLog:{}", idNo, JSONObject.toJSONString(validationLog));
                    if (validationLog == null) {
                        log.info("未查询到订单 validationLog is null!");
                        return createPausedProcessResult("ESign推送回灌协议暂未查到validationLog");
                    }
                    bizSerial = validationLog.getUid();
                    borrowerUid = validationLog.getUid();
                } else if (sumitLink.equals("01")) {
                    String cooppfApplCde = (String) exts.get("cooppf_appl_cde");
                    CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(cooppfApplCde);
                    if (creditInfo == null) {
                        log.info("未查询到授信数据 creditInfo is null!");
                        return createPausedProcessResult("ESign推送回灌协议暂未查到授信信息");
                    }
                    bizSerial = creditInfo.getUid();
                    borrowerUid = creditInfo.getUid();
                } else {
                    //借款合同、协议
                    String cooppfApplCde = (String) exts.get("cooppf_appl_cde");
                    StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(cooppfApplCde);

                    if (stageOrder == null) {
                        log.info("未查询到订单 stageOrder is null!");
                        return createPausedProcessResult("ESign推送回灌协议暂未查到订单");
                    }
                    bizSerial = stageOrder.getStageOrderNo();
                    borrowerUid = stageOrder.getUid();
                }


                if (StringUtils.isNotEmpty(bizSerial)) {
                    contractSignLogs = contractSignLogService.selectByStageOrderNoAndTemplateCodes(bizSerial, getTemplateCodes(fileNames, exts));
                    List<ContractRechargeReq> esignSecondSignList = new ArrayList<>();
                    List<EsignMsg> esignMsgs = new ArrayList<EsignMsg>();
                    for (String fileName : fileNames) {
                        String templateCode = getTemplateCode(fileName, exts);
                        if (StringUtils.isNotEmpty(templateCode)) {
                            esignMsgs.add(EsignMsg.builder()
                                    .bizSerial(bizSerial)
                                    .borrowerUid(borrowerUid)
                                    .templateCode(templateCode)
                                    .build());
                            // 推送回灌消息
                            esignSecondSignList.add(ContractRechargeReq.builder().orderNo(bizSerial)
                                    .uid(borrowerUid)
                                    .bucketName(bucketName)
                                    .contractInfoList(getContractInfoList(templateCode, getFilePath(fileGwNotifyReq.getResultPath(), fileName))).build());
                        }
                    }

                    if (CollectionUtils.isEmpty(contractSignLogs)) {
                        if (CollectionUtils.isNotEmpty(esignMsgs) && CollectionUtils.isNotEmpty(esignSecondSignList)) {
                            //es入库
                            contractSignLogService.batchInsert(esignMsgs);
                            //发送ESIGN
                            sendContractRecharge(esignSecondSignList);
                        }
                        return createPausedProcessResult("等待ESign推送回灌协议结果确认");
                    } else if (contractSignLogs.stream()
                            .anyMatch(contractSignLog -> !ESignStateEnum.SUCCESS.name().equals(contractSignLog.getContractStatus()))) {
                        if (contractSignLogs.stream()
                                .anyMatch(contractLog -> this.isMoreThanHalfHour(contractLog.getUpdatedAt()))) {
                            //更新数据
                            contractSignLogService.batchUpdate(contractSignLogs);
                            if (CollectionUtils.isNotEmpty(esignSecondSignList)) {
                                //发送ESIGN
                                sendContractRecharge(esignSecondSignList);
                            }
                        } else {
                            log.info("订单{}重复推送Esign时间间隔未达标", bizSerial);
                        }
                        return createPausedProcessResult("等待ESign推送回灌协议结果确认");
                    } else {
                        return createSuccessProcessResult();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("ESign消息推送失败", e);
            return createPausedProcessResult("ESign回灌协议消息推送失败");
        }
        return createPausedProcessResult("等待ESign推送回灌协议结果确认");
    }

    private void sendContractRecharge(List<ContractRechargeReq> esignSecondSignList) {
        for (ContractRechargeReq contractRechargeReq : esignSecondSignList) {
            ContractCreatedResp contractCreatedResp = contractFeignClient.contractRecharge(contractRechargeReq);
            if (contractCreatedResp != null) {
                //更新回灌协议状态
                ContractSignLog contractSignLog = new ContractSignLog();
                contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
                contractSignLogService.updateSignLogByOrderNoAndType(contractSignLog, contractRechargeReq.getOrderNo(), getTemplateCode(contractRechargeReq));
            }
        }
    }

    private String getTemplateCode(ContractRechargeReq contractRechargeReq) {
        List<ContractRechargeReq.ContractInfo> contractInfoList = contractRechargeReq.getContractInfoList();
        if (CollectionUtils.isNotEmpty(contractInfoList)) {
            ContractRechargeReq.ContractInfo contractInfo = contractInfoList.get(0);
            return contractInfo.getTemplateCode();
        }
        return null;
    }

    private ValidationLog getValidationLogByIdNo(String idNo) {
        return validationLogService.getValidationLogByIdNo(idNo);
    }

    private List<String> getTemplateCodes(List<String> fileNames, Map<String, Object> exts) {
        List<String> templateList = Lists.newArrayList();
        for (String fileName : fileNames) {
            String templateCode = getTemplateCode(fileName, exts);
            if (StringUtils.isNotEmpty(templateCode)) {
                templateList.add(templateCode);
            }
        }
        return templateList;
    }

    private String getFilePath(String resultPath, String fileName) {
        if (StringUtils.isNotEmpty(resultPath)) {
            return resultPath + "/" + fileName;
        }
        return null;
    }

    private String getTemplateCode(String fileName) {
        if (fileName.startsWith("09_")) {
            //授信协议
            return configs.getContractCodeMap().get("09");
        } else if (fileName.startsWith("10_")) {
            //个人信息查询和使用授权书
            return configs.getContractCodeMap().get("10");
        } else if (fileName.startsWith("11_")) {
            //个人信用报告查询授权书
            return configs.getContractCodeMap().get("11");
        } else if (fileName.startsWith("13_")) {
            //借款协议
            return configs.getContractCodeMap().get("13");
        } else if (fileName.startsWith("08_")) {
            //扣款协议
            return configs.getContractCodeMap().get("08");
        }
        return null;
    }

    private String getTemplateCode(String fileName, Map<String, Object> exts) {
        if (exts.containsKey("bank")) {
            String bank = (String) exts.get("bank");
            Map<String, Object> bankProperties = configs.getBankProperties().get(bank);
            JSONObject templateCodeJson = JSONObject.parseObject(bankProperties.get("templateCode").toString());
            if (fileName.startsWith("09_")) {
                //授信协议
                return templateCodeJson.getString("09");
            } else if (fileName.startsWith("10_")) {
                //个人信息查询和使用授权书
                return templateCodeJson.getString("10");
            } else if (fileName.startsWith("11_")) {
                //个人信用报告查询授权书
                return templateCodeJson.getString("11");
            } else if (fileName.startsWith("13_")) {
                //借款协议
                return templateCodeJson.getString("13");
            } else if (fileName.startsWith("08_")) {
                //扣款协议
                return templateCodeJson.getString("08");
            } else if (fileName.startsWith("94_")) {
                //非学生非无收入群体承诺函
                return templateCodeJson.getString("94");
            }
        } else {
            return getTemplateCode(fileName);
        }

        return null;
    }

    private boolean isMoreThanHalfHour(Date updatedAt) {
        if (updatedAt == null) {
            return true;
        }
        DateTime curDateTime = DateTime.now();
        DateTime updatedAtDateTime = new DateTime(updatedAt);
        return curDateTime.compareTo(updatedAtDateTime.plusMinutes(HALF_HOUR)) >= 0;
    }

    private List<ContractRechargeReq.ContractInfo> getContractInfoList(String templateCode, String filePath) {
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
        contractInfo.setFilePath(filePath);
        contractInfo.setTemplateCode(templateCode);
        contractInfoList.add(contractInfo);
        return contractInfoList;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}