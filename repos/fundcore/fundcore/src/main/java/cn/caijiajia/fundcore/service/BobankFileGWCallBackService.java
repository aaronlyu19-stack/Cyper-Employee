package cn.caijiajia.fundcore.service;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 文件网关回调
 *
 * @author GengZhuozhuo
 * @date 2019-09-25
 */
@Slf4j
@Service
public class BobankFileGWCallBackService extends FoundConfigGwCallBackService {


    // todo-gzz:error 不同环境此桶名不一致，和gw_file_path中destResourceId 对应的桶一致
    // todo-gzz: sit
//    private static final String SECOND_ESIGN_BUCKET_NAME = "bankgateway-sit";
    // todo-gzz: prod
    private static final String SECOND_ESIGN_BUCKET_NAME = "lattebank-bankgateway";

    @Autowired
    private ESignConfigs eSignConfigs;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignProducer eSignProducer;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {

        // filegw中interfaceId
        String interfaceId = fileGwNotifyReq.getInterfaceId();

        Map<String, EsignConfig.BankEsignInfo> eSignInfos = eSignConfigs.getESignInfos();

        log.info("Bobank contract esign interfaceId={},  eSignInfos={}", interfaceId, JSONObject.toJSONString(eSignInfos));

        EsignConfig.BankEsignInfo rechargeEsign = eSignInfos.values().stream()
                .filter(bankEsignInfo -> {
                    if (StringUtils.isBlank(bankEsignInfo.getRechargeFileGwTransferId())
                            || bankEsignInfo.getNeedRecharge() == null) {
                        return false;
                    }

                    return bankEsignInfo.getRechargeFileGwTransferId().equals(interfaceId)
                            && bankEsignInfo.getNeedRecharge();
                })
                .findFirst()
                .get();


        if (rechargeEsign != null) {
            // 蓝海协议回灌
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());

            // 协议路径：bobank/contract/${CURR_DATE#DATE:yyyyMMdd|-1}/001_loan_$loanApplyid_10.pdf
            String resultPath = fileGwNotifyReq.getResultPath();
            String loanNo = parseLoanNo(resultPath);
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);

            if (stageOrder != null) {

                if (!rechangeIsOk(rechargeEsign.getTemplateCode(), stageOrder.getStageOrderNo())) {
                    // 协议回灌桶名
                    String secondEsignBucketName = SECOND_ESIGN_BUCKET_NAME;
                    Map<String, Object> bankPropertiesConfig = configs.getBankProperties().get(getBank());
                    if (MapUtils.isNotEmpty(bankPropertiesConfig) && bankPropertiesConfig.get("second_esign_bucket_name") != null) {
                        secondEsignBucketName = (String) bankPropertiesConfig.get("second_esign_bucket_name");
                        log.info("Bobank fileGw call back bankPropertiesConfig={}, secondEsignBucketName={}", JSONObject.toJSONString(bankPropertiesConfig), secondEsignBucketName);
                    }

                    EsignSecondSign secondSignMsg = EsignSecondSign.builder()
                            .bizSerial(stageOrder.getStageOrderNo())
                            .templateCode(rechargeEsign.getTemplateCode())
                            .borrowerUid(stageOrder.getUid())
                            .bucketName(secondEsignBucketName)
                            .filePath(resultPath)
                            .build();

                    // 向esign发送协议回灌消息
                    eSignProducer.sendEsignSecond(secondSignMsg);
                    return RespCode.EXCEPT;
                }

                return RespCode.SUCCESS;
            }

            log.info("Bobank contract rechange loanNo={}, stageOrder info={}", loanNo, JSONObject.toJSONString(stageOrder));
            return RespCode.EXCEPT;
        }

        return RespCode.EXCEPT;
    }

    @Override
    protected String getBank() {
        return BankEnum.BOBANK.name();
    }

    /**
     * 协议路径中截取借据号
     *
     * @param filePath
     * @return
     */
    public static String parseLoanNo(String filePath) {
        String[] split = StringUtils.split(filePath, "/");
        String fileName = split[split.length - 1];
        String[] fileNameSplit = StringUtils.split(fileName, "_");
        // 借据号
        return fileNameSplit[3];
    }

    private boolean rechangeIsOk(String tmplCode, String orderNo) {
        List<ContractSignLog> csLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(orderNo, tmplCode);
        if (csLogs == null || csLogs.size() == 0) {
            ContractSignLog contractLog = new ContractSignLog();
            contractLog.setStageOrderNo(orderNo);
            contractLog.setContractType(tmplCode);
            contractLog.setContractStatus(ESignStateEnum.INIT.name());
            contractLog.setConrtactSignSuccessTime(new Date());
            contractLog.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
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
}
