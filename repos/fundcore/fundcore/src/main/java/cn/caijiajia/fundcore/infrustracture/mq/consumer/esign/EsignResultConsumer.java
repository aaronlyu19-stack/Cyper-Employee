package cn.caijiajia.fundcore.infrustracture.mq.consumer.esign;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundCoreFlowRestoreService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Esign结果处理
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 20:14
 * @Version 1.0
 **/
@Slf4j
@Component
public class EsignResultConsumer {

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private FundCoreFlowRestoreService fundCoreFlowRestoreService;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractSignLogService contractSignLogService;

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private ContractParamService contractParamService;
    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 消费esign签约信息
     *
     * @param result
     */
    public void receiveEsignMsg(@Payload EsignResult result) {
        log.info("esign消息内容：{}", JSONObject.toJSONString(result));
        if (ESignStateEnum.SUCCESS.name().equals(result.getStatus()) && StringUtils.isNotBlank(result.getFilePath())) {
            String bizSerial = result.getBizSerial();
            String tmplCode = result.getTemplateCode();
            String filePath = result.getFilePath();
            String handleBank = eSignConfigAnalysisService.handleMsg(tmplCode);
            if (handleBank != null) {
                try {
                    // 解析当前esign对应的bank并存入线程本地变量
                    DbKeyThreadlocalStore.setBankThreadLocal(handleBank);
                    /*if(contractMigrate(handleBank,bizSerial)){
                        return ;
                    }*/
                    ContractLog log = contractLogService.queryContractLog(bizSerial, tmplCode);
                    if (log != null) {
                        zjrcSpecialHandle(log, handleBank, filePath, result.getBucketName());
                        ContractLog upParam = new ContractLog();
                        upParam.setState(ESignStateEnum.SUCCESS.name());
                        upParam.setS3Path(filePath);
                        upParam.setS3Bucket(result.getBucketName());
                        contractLogService.updateLogBySerialAndName(upParam, bizSerial, tmplCode);
                        // 重启业务流
                        restoreBizFlow(log, handleBank);
                    } else {
                        ContractLog contractLog = new ContractLog();
                        contractLog.setContractSerial(bizSerial);
                        contractLog.setContractName(tmplCode);
                        contractLog.setState(ESignStateEnum.SUCCESS.name());
                        contractLog.setS3Path(filePath);
                        contractLog.setS3Bucket(result.getBucketName());
                        contractLog.setCreatedAt(new Date());
                        contractLog.setS3Bucket(result.getBucketName());
                        contractLog.setFund(handleBank);
                        contractLogService.insertSelective(contractLog);
                    }
                } finally {
                    DbKeyThreadlocalStore.clearBankThreadLocal();
                }
            }
        }
    }

    /**
     * 标准协议流程直接调接口，不走消息
     * @param bank
     * @param stageOrderNo
     * @return
     */
    private boolean contractMigrate(String bank,String stageOrderNo){
        if(contractTransitService.contractMigrateFundSwitch(bank)){
            List<ContractParam> contractParams = contractParamService.queryContractParamByStageOrderNos(Arrays.asList(stageOrderNo));
            if(CollectionUtils.isNotEmpty(contractParams)){
                return true;
            }
        }
        return false;
    }

    private void zjrcSpecialHandle(ContractLog contractLog, String handleBank, String filePath, String bucketName) {
        if (BankEnum.ZJRCBANK.name().equals(handleBank) && contractLog.getCreatedAt().before(DateUtils.stringToDate("20230104", DateStyle.YYYYMMDD))
                && "zjnsyh_grjkxy".equals(contractLog.getContractName())) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractLog.getContractSerial());
            EsignConfig.BankEsignInfo bankEsignInfo = eSignConfigs.getESignInfos().get("zjrcbank.loan.contract");
            List<SubFileTransferReq> subFileTransferReqs = Lists.newArrayList(SubFileTransferReq.builder()
                    .s3Bucket(bucketName)
                    .srcFileId(filePath)
                    //区分授信和借款的申请号
                    .dstFileName(String.format(bankEsignInfo.getExactData(), stageOrder.getTransSerial()))
                    .build());
            Map<String, Object> extFiledMap = new HashMap<>();
            extFiledMap.put("applyDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD));
            extFiledMap.put("updateType", "loan");
            extFiledMap.put("zipName", stageOrder.getTransSerial() + ".zip");
            extFiledMap.put("applyNo", stageOrder.getTransSerial());

            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder()
                    .extField(extFiledMap).bizSerial(UUID.randomUUID().toString())
                    .interfaceId("u.zjrcbank.credit.file")
                    .subFileTransferReqs(subFileTransferReqs).build());
            if (transfer != null
                    && transfer.isAccept()
                    && "2000".equals(transfer.getCode())) {
                log.info("重传紫金借款协议成功:{}", contractLog.getContractSerial());
            } else {
                throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
            }

        }
    }

    private void restoreBizFlow(ContractLog contractLog, String handleBank) {
        String contractSerial = contractLog.getContractSerial();
        List<ContractLog> contractLogs = contractLogService.selectByOrderNo(contractLog.getContractSerial());

        // 这里区分uid和订单号两种
        String bizSerial = null;
        if (contractLogs.stream().allMatch(log -> ESignStateEnum.SUCCESS.name().equals(log.getState()))) {
            if (contractSerial.contains("-")) {
                CreditInfo info = creditInfoService.queryCreditInfoByUid(contractSerial);
                bizSerial = info != null ? info.getRsv3() : null;
            } else {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(contractSerial);
                bizSerial = order != null ? order.getBizSerial() : null;
            }
        }

        if (StringUtils.isNotBlank(bizSerial)) {
            log.info("接受协议生成成功消息，拉起业务流:{}", bizSerial);
            queryEsignPausedFlow(bizSerial, handleBank);
        }
    }

    private void queryEsignPausedFlow(String bizSerial, String bank) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andExecStatusEqualTo(BizFlowStatus.PAUSED.toString());
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        // 拉起业务流
        if (bfFlowInfos != null && !bfFlowInfos.isEmpty()) {
            fundCoreFlowRestoreService.processTask(bfFlowInfos, bank);
        }
    }

    /**
     * 消费回灌签约信息
     *
     * @param result
     */
    public void receiveEsignSecondMsg(@Payload EsignResult result) {
        log.info("second esign消息内容：{}", JSONObject.toJSONString(result));
        if (ESignStateEnum.SUCCESS.name().equals(result.getStatus()) && StringUtils.isNotBlank(result.getFilePath())) {
            String bizSerial = result.getBizSerial();
            String tmplCode = result.getTemplateCode();
            String filePath = result.getFilePath();
            String handleBank = eSignConfigAnalysisService.handleMsg(tmplCode);
            if (handleBank != null) {
                if (handleBank.equals(BankEnum.FUMIN.toString())) {
                    filePath = result.getBucketName() + "|" + result.getFilePath();
                }
                try {
                    // 解析当前esign对应的bank并存入线程本地变量
                    DbKeyThreadlocalStore.setBankThreadLocal(handleBank);
                    List<ContractSignLog> logs = contractSignLogService.selectByStageOrderNoAndTemplateCode(bizSerial, tmplCode);
                    if (logs != null && logs.size() > 0) {
                        ContractSignLog upParam = new ContractSignLog();
                        upParam.setContractStatus(ESignStateEnum.SUCCESS.name());
                        upParam.setContractPath(filePath);
                        upParam.setConrtactSignSuccessTime(new Date());
                        contractSignLogService.updateSignLogByOrderNoAndType(upParam, bizSerial, tmplCode);
                    } else {
                        ContractSignLog contractLog = new ContractSignLog();
                        contractLog.setStageOrderNo(bizSerial);
                        contractLog.setContractType(tmplCode);
                        contractLog.setContractPath(filePath);
                        contractLog.setContractStatus(ESignStateEnum.SUCCESS.name());
                        contractLog.setConrtactSignSuccessTime(new Date());
                        contractLog.setFund(handleBank);
                        contractSignLogService.insertSelective(contractLog);
                    }
                } finally {
                    DbKeyThreadlocalStore.clearBankThreadLocal();
                }
            }
        }
    }
}
