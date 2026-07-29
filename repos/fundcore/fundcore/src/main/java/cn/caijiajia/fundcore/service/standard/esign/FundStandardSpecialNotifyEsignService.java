package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.AbstractEsignRechargeService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.PSBCXJ)
public class FundStandardSpecialNotifyEsignService extends AbstractEsignRechargeService implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private IFileTransferService fileTransferService;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate,String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());

        if (BankEnum.ZHONGANBX.name().equals(stageOrder.getFund())) {
            filteRechargedEsigns(rechargedEsigns, stageOrder);
        }
        if (CollectionUtils.isEmpty(rechargedEsigns)) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (null == creditInfo) {
            log.info("根据配置，未获取到订单{}授信记录", orderNo);
        }
        //如果是振兴非联合贷
        if(BankEnum.ZXBANK.name().equals(stageOrder.getFund()) && !getUniteFlag(stageOrder)){
            rechargedEsigns=rechargedEsigns.stream().filter(bankEsignInfo->!"zxbank.lhdzhsqs.contract".equals(bankEsignInfo.getInterfaceId())).collect(toList());
        }
        // 判断协议是否已回灌完成
        List<EsignConfig.BankEsignInfo> unRechargedEsigns = rechargedEsigns.stream()
                // 筛选未回灌的合同
                .filter(bankEsignInfo -> bankEsignInfo.getRechargeExts()!=null)
                .filter(bankEsignInfo -> !isEsignRechargeOk(bankEsignInfo.getTemplateCode(), orderNo, stageOrder.getFund()))
                .collect(toList());
        if (org.apache.commons.collections.CollectionUtils.isEmpty(unRechargedEsigns)) {
            log.info("订单{}协议已回灌完成，无需再次回灌", orderNo);
            return;
        }
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        // 执行文件传输
        unRechargedEsigns.stream()
                .map(bankEsignInfo -> {
                    try {
                        FileTransferResultBo resultBo;
                        //获取S3协议文件路径
                        String fileName = contractRechargeToEsignService.getS3FilePath(stageOrder, stageOrder.getFund(), bankEsignInfo.getTemplateCode(), creditInfo);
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
        if(!CollectionUtils.isEmpty(contractInfoList)){
            contractRechargeToEsignService.pushContractToEsign(contractInfoList, stageOrder);
        }else{
            log.info("FundStandardSpecialNotifyEsignService-not-exists-specialfile,{}",orderNo);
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
    @Override
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        // 执行文件传输
        String folderName = new StringBuilder().append("/").append(bank).append("/")
                .append(bankEsignInfo.getTemplateCode()).toString();
        String applyNo = order.getTransSerial();

        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("applyNo", applyNo);
        exts.put("folderName", folderName);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);

        return resultBo;
    }

    private String getImgType(String templateCode) {
        if (templateCode.contains("CYCFC.wtbzht")) {
            return "10";
        }

        if (templateCode.contains("CYCFC.jkht")) {
            return "7";
        }
        return "";
    }

    private String getApplCde(JSONObject respInfoJson) {
        if (respInfoJson == null || !respInfoJson.containsKey("creditResult")) {
            return "";
        }
        JSONObject creditResult = respInfoJson.getJSONObject("creditResult");
        if (!creditResult.containsKey("creditNo")) {
            return "";
        }
        return creditResult.getString("creditNo");
    }

    //根据返回判断是否为联合贷
    private  Boolean getUniteFlag(StageOrder stageOrder) {
        if (stageOrder.getRespInfo() != null) {
            JSONObject lendResponseJson = JSONObject.parseObject(stageOrder.getRespInfo());
            if (lendResponseJson.containsKey("uniteFlag")) {
                return (Boolean) lendResponseJson.get("uniteFlag");
            }
        }
        return false;
    }


    /**
     * 根据资方实际返回背后资方过滤需要回灌的具体协议信息
     * @param rechargedEsigns
     * @param stageOrder
     * @return void
     */
    public void filteRechargedEsigns(List<EsignConfig.BankEsignInfo> rechargedEsigns, StageOrder stageOrder) {
        //根据资方实际返回的放款方获取所需回灌的协议
        JSONObject extend = JSONObject.parseObject(stageOrder.getExtend());
        String variableInterestBankCode = extend.getString("variableInterestBankCode");
        Map<String, Object> bankMap = configs.getBankProperties().get("zhonganbxContractTemplate");
        if (variableInterestBankCode != null && bankMap.containsKey(variableInterestBankCode)) {
            Object templates = bankMap.get(variableInterestBankCode);
            if (templates instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> contractTemplates = (List<String>) templates;
                if (contractTemplates.size() > 0) {
                    List<EsignConfig.BankEsignInfo> filtered = rechargedEsigns.stream()
                            .filter(esign -> contractTemplates.contains(esign.getTemplateCode()))
                            .collect(Collectors.toList());
                    rechargedEsigns.clear();
                    rechargedEsigns.addAll(filtered);
                }
            }
        }
    }

}
