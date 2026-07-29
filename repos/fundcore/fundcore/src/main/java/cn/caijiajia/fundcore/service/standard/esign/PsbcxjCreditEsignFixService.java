package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.AbstractEsignRechargeService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;


/**
 * @author yuboyang
 */
@Slf4j
@Service
public class PsbcxjCreditEsignFixService extends AbstractEsignRechargeService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private IFileTransferService fileTransferService;
    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private ESignConfigs eSignConfigs;

    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    private static final ThreadLocal<Properties> LOCAL_PROPERTIES = ThreadLocal.withInitial(() -> new Properties());
    private static final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper(SystemPropertyUtils.PLACEHOLDER_PREFIX,
            SystemPropertyUtils.PLACEHOLDER_SUFFIX);

    public void recharge(Date beginDate, Date endDate) {
        List<CreditInfo> creditInfo = creditInfoService.queryCreditInfoByDate(beginDate, endDate);
        List<String> credits = creditInfo.stream().map(creditInfo1 -> creditInfo1.getRsv1()).filter(Objects::nonNull).collect(Collectors.toList());
        for (String creditNo : credits) {
            rechargeEsignDownLoad(creditNo, new Date());
        }

    }

    public void rechargeEsignDownLoad(String creditNo, Date execDate) {
        CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(creditNo);
        // 根据资方判断需要回灌的内容
        List<String> bankInterfaceIds = new ArrayList<>();
        bankInterfaceIds.add("zyxj.khzqqrs.contract");
        List<EsignConfig.BankEsignInfo> rechargedEsigns = getRechargeInfos(bankInterfaceIds);
        if (CollectionUtils.isEmpty(rechargedEsigns)) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", creditNo);
        }
        if (null == creditInfo) {
            log.info("根据配置，未获取到订单{}授信记录", creditNo);
        }
        // 判断协议是否已回灌完成
        List<EsignConfig.BankEsignInfo> unRechargedEsigns = rechargedEsigns.stream()
                // 筛选未回灌的合同
                .filter(bankEsignInfo -> bankEsignInfo.getRechargeExts() != null)
                //插入contractSignLog记录
                .filter(bankEsignInfo -> !EsignRechargeOk(bankEsignInfo.getTemplateCode(), creditNo, BankEnum.PSBCXJ.name()))
                .collect(toList());
        if (org.apache.commons.collections.CollectionUtils.isEmpty(unRechargedEsigns)) {
            log.info("订单{}协议已回灌完成，无需再次回灌", creditNo);
            return;
        }
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        // 执行文件传输
        unRechargedEsigns.stream()
                .map(bankEsignInfo -> {
                    try {
                        FileTransferResultBo resultBo;
                        //获取S3协议文件路径
                        String fileName = getS3FilePath(BankEnum.PSBCXJ.name(), bankEsignInfo.getTemplateCode(), creditInfo);
                        if (s3Service.doesObjectExist(bucketName, fileName)) {
//                            resultBo = FileTransferResultBo.builder().dstPath(fileName).build();
                            ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
                            contractInfo.setFilePath(fileName);
                            contractInfo.setTemplateCode(bankEsignInfo.getTemplateCode());
                            contractInfoList.add(contractInfo);
                        } else {
                            // 执行文件传输，返回null则失败
                            //resultBo = transfer(bankEsignInfo, stageOrder.getFund(), stageOrder, execDate);
                            log.info("rechargeEsignDownLoad-fileName-resultBo,{}", fileName);
                            // 封装回灌消息
//                            return resultBo == null ? null : EsignSecondSign.builder()
//                                    .bizSerial(orderNo)
//                                    .templateCode(bankEsignInfo.getTemplateCode())
//                                    .borrowerUid(stageOrder.getUid())
//                                    .bucketName(bucketName)
//                                    .filePath(resultBo.getDstPath())
//                                    .build();
                        }

                    } catch (Exception e) {
                        log.warn("执行文件传输失败", e);
                    }
                    return true;
                }).collect(toList());

        //通知Esign协议协议回灌结果
        if (!CollectionUtils.isEmpty(contractInfoList)) {
            pushContractToEsign(contractInfoList, creditInfo);
        } else {
            log.info("PsbcxjCreditEsignFixService-not-exists-specialfile,{}", creditNo);
        }
    }

    /**
     * 根据接口ID选择需要回灌的信息
     *
     * @param interfaceIds
     * @return
     */
    private List<EsignConfig.BankEsignInfo> getRechargeInfos(List interfaceIds) {
        List<String> bankInterfaceId = interfaceIds;
        if (bankInterfaceId != null) {
            List<EsignConfig.BankEsignInfo> esignInfos = bankInterfaceId.stream()
                    .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                    // 筛选需要回灌的配置信息
                    .filter(bankEsignInfo -> {
                        if (bankEsignInfo.getNeedRecharge() == null) {
                            return false;
                        }
                        return bankEsignInfo.getNeedRecharge();
                    })
                    .collect(toList());
            return esignInfos;
        }
        return null;
    }


    /**
     * 通知Esign协议回灌资方地址并更新回灌表状态
     *
     * @param contractInfoList
     * @param creditInfo
     * @return
     */
    private boolean pushContractToEsign(List<ContractRechargeReq.ContractInfo> contractInfoList, CreditInfo creditInfo) {
        try {
            if (contractInfoList == null || contractInfoList.isEmpty()) {
                log.warn("拉取资方协议失败，待重试，{},{}", creditInfo.getRsv1());
                return false;
            }
            // 推送回灌消息
            ContractCreatedResp contractCreatedResp = contractFeignClient.contractRecharge(
                    ContractRechargeReq.builder()
                            .orderNo(creditInfo.getUid())
                            .uid(creditInfo.getUid())
                            .bucketName(bucketName)
                            .contractInfoList(contractInfoList).build());
            log.info("ContractRechargeToEsignService协议系统接结果，{},{}", JSONObject.toJSONString(contractCreatedResp), creditInfo.getRsv1());
            if (contractCreatedResp != null) {
                contractInfoList.stream().forEach(contractInfo -> {
                    //更新回灌协议状态
                    ContractSignLog contractSignLog = new ContractSignLog();
                    contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
                    contractSignLog.setContractPath(contractInfo.getFilePath());
                    contractSignLogService.updateContractSignLogByOrderNo(creditInfo.getRsv1(), contractInfo.getTemplateCode(), contractSignLog);
                });
                return true;
            }
        } catch (Exception e) {
            log.warn("协议系统接收异常，待重试，{},{}", creditInfo.getRsv1(), e);
        }
        return false;
    }

    private String getS3FilePath(String bank, String templateCode, CreditInfo creditInfo) {
        // 约定下载路径为：EsignRecharge_资方名称/协议名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.ESIGN_RECHARGE_PATH, bank)).append("/");
        List<Map<String, String>> pathlist = commonConfigs.getContractS3PathConfig().get(bank);
        String s3path = null;
        log.info("bulidContractInfoList_pathlist=,{}", JSONObject.toJSONString(pathlist));
        if (pathlist != null) {
            s3path = pathlist.get(1).get(templateCode);
        }
        if (s3path != null) {
            LendForm lendForm = new LendForm();
            lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            lendForm.setAssetId(creditInfo.getChannel());
            lendForm.setUid(creditInfo.getUid());
            lendForm.setBizSerial(UUID.randomUUID().toString());
            LendTransBo lendTransBo = LendTransBo.builder()
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .assetId(lendForm.getAssetId())
                    .lendForm(lendForm)
                    .lendProcess(LendProcessParam.builder()
                            .creditApplyNo(creditInfo.getRsv1())
                            .build())
                    .build();
            getProperties(lendTransBo);
            fileNameBuilder.append(resolveValue(s3path));
            log.info("bulidContractInfoList_fileName=,{}", JSONObject.toJSONString(fileNameBuilder));
            return fileNameBuilder.toString();
        }
        return null;
    }

    /**
     * 解析字符串
     *
     * @param rawString
     * @return
     */
    protected String resolveValue(String rawString) {
        return helper.replacePlaceholders(rawString, LOCAL_PROPERTIES.get());
    }

    /**
     * 补充对应解析值
     *
     * @param lendTransBo
     * @return
     */
    protected Properties getProperties(LendTransBo lendTransBo) {
        Properties properties = LOCAL_PROPERTIES.get();
        String creditApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getCreditApplyNo)
                .orElseGet(() -> {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                    return creditInfo != null ? creditInfo.getCreditNo() : null;
                });
        if (!Strings.isNullOrEmpty(creditApplyNo)) {
            properties.setProperty("creditApplyNo", creditApplyNo);
        }
        return properties;
    }
    /**
     * 合同回签是否已完成
     *
     * @param tmplCode
     * @param creditNo
     * @return
     */
    protected boolean EsignRechargeOk(String tmplCode, String creditNo, String bank) {
        List<ContractSignLog> csLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(creditNo, tmplCode);
        if (csLogs == null || csLogs.size() == 0) {
            ContractSignLog contractLog = new ContractSignLog();
            contractLog.setStageOrderNo(creditNo);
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

}
