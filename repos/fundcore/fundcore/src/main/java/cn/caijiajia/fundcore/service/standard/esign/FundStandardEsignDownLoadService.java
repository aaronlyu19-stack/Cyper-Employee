package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ContractRechargeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechageFileOperateService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XYXJ, supportBanks = {BankEnum.CYCFC,BankEnum.GMTRUST,BankEnum.MEIZHOUBANK,BankEnum.MZXWDBANK,
        BankEnum.YGXJCFC,BankEnum.QINNOBANK,BankEnum.XZTRUSTV2,BankEnum.HYCFC,BankEnum.HAIERCASH,BankEnum.JSCFC,BankEnum.KUNLUNBANK,BankEnum.HECFC})
public class FundStandardEsignDownLoadService implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;

    @Autowired
    private IFileTransferService fileTransferService;

    @Autowired
    private Configs configs;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;
    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate,String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());
        if (CollectionUtils.isEmpty(rechargedEsigns)) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
        }

        // 执行文件传输
        rechargedEsigns.stream().forEach(bankEsignInfo -> {
            try {
                // 执行文件传输
                transfer(bankEsignInfo, stageOrder.getFund(), stageOrder, execDate,type);
            } catch (Exception e) {
                log.warn("执行文件传输失败", e);
            }
        });
    }

    /**
     * 判断OSS上是否存在文件
     * 【按订单重拉的无需判断，需重复请求filegw覆盖原文件[避免文件损坏的情况]；日常增量订单若OSS上存在文件则无需重复拉文件】
     *
     * @param bankEsignInfo 协议信息
     * @param order 订单信息
     * @param creditInfo 授信信息
     * @param type 1.按订单补回灌；2.日常增量回灌
     * @return
     */
    private boolean doesObjectExist(EsignConfig.BankEsignInfo bankEsignInfo,  StageOrder order,CreditInfo creditInfo,String type){
        if(Objects.equal(type, ContractRechargeEnum.RECHARGE_BY_DIF.getCode())){
            return false;
        }
        CommonEsignRechargeBo commonEsignRechargeBo = CommonEsignRechargeBo.builder()
                .bank(order.getFund())
                .contractTemplateCode(bankEsignInfo.getTemplateCode())
                .shuheFileName(null)
                .stageOrderNo(order.getStageOrderNo())
                .bizDate(DateUtils.dateToString(order.getBizDate(),DateStyle.YYYYMMDD)).build();
        boolean existFile =  contractRechageFileOperateService.doesObjectExist(commonEsignRechargeBo,order,creditInfo);
        return existFile;
    }

    /**
     * 执行文件传输
     *
     * @param bankEsignInfo
     * @param bank
     * @param order
     * @return
     */
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate,String type) {
        // 执行文件传输
        String folderName = new StringBuilder().append("/").append(bank).append("/")
                .append(bankEsignInfo.getTemplateCode()).toString();
        String applyNo = order.getTransSerial();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());

        //添加判断逻辑，若JOB增量回灌的协议订单，OSS上如果存在该文件，则无需请求filegw将文件从SFTP转存到OSS
        boolean existFile = doesObjectExist(bankEsignInfo,order,creditInfo,type);
        if(existFile){
            return null;
        }

        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("creditNo", creditInfo !=null ? creditInfo.getCreditNo() : null);
        exts.put("creditApplyNo", getCreditApplyNo(order) != null ? getCreditApplyNo(order) :(creditInfo !=null ? creditInfo.getRsv1() : null));
        exts.put("creditAt", convertCreditAt(order,creditInfo));
        exts.put("applyNo", applyNo);
        exts.put("folderName", folderName);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        exts.put("projNo", configs.getFundAssetId().get(order.getAssetId()));
        exts.put("applySeq",applyNo);

        if (order.getFund().equals(BankEnum.CYCFC.name())) {
            Map<String, Object> bankProperties = configs.getBankProperties().get(order.getFund());
            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
            exts.put("channelId", bankProperties.get("channelId"));
            exts.put("applCde", getApplCde(JSONObject.parseObject(order.getRespInfo())));
            exts.put("idNo", userInfo.getIdentificationNo());
            exts.put("imgType", getImgType(bankEsignInfo.getTemplateCode()));
        }
        if (order.getFund().equals(BankEnum.HECFC.name())) {
            LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
            exts.put("fundLendApplyNo", lendProcessParam.getFundLendApplyNo());
        }
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);

        return resultBo;
    }

    private String convertCreditAt(StageOrder order,CreditInfo creditInfo){
        if(StringUtils.isNotBlank(order.getCreditApplyNo()) && creditInfo != null){
            CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByApplyNo(order.getCreditApplyNo());
            return creditInfoSnapshot!=null ? DateUtils.dateToString(creditInfoSnapshot.getCreatedAt(), DateStyle.YYYYMMDD) : DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD);
        }
        return creditInfo !=null ? DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD) : null;
    }

    private String getCreditApplyNo(StageOrder stageOrder){
        try{
            if(Lists.newArrayList(BankEnum.MSFUND.name()).contains(stageOrder.getFund())){
                return JSONObject.parseObject(stageOrder.getRespInfo()).getString("creditApplyNo");
            }
        }catch (Exception e){
            log.warn("协议回灌获取授信流水号异常，{}",JSONObject.toJSONString(stageOrder));
        }
        return StringUtils.isNotBlank(stageOrder.getCreditApplyNo()) ? stageOrder.getCreditApplyNo() : null;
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
}
