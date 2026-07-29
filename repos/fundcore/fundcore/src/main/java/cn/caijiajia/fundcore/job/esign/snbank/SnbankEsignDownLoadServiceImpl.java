package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractParam;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractParamService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechageFileOperateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 苏宁银行协议回灌
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SNBANK)
public class SnbankEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractParamService contractParamService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);

            //1.苏宁协议回灌起始日之前的无需回灌
            String rechargeStartDate = getContractRechargeStartDate(stageOrder.getFund());
            if (StringUtils.isBlank(rechargeStartDate)
                    || DateUtils.stringToDate(rechargeStartDate, DateStyle.YYYY_MM_DD).compareTo(stageOrder.getBizDate()) >= 0) {
                return;
            }

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());

            //2.联合贷的差异化协议初始化数据至【contract_sign_log】
            LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
            QuotaHandleResult quotaHandleResult = Optional.ofNullable(lendProcessParam.getLendResult()).orElse(null);
            if (Objects.nonNull(quotaHandleResult)) {
                //0:非资方联合放款 1:资方联合放款
                String loanMode = quotaHandleResult.getUniteFlag();
                if (loanMode.equals("1")) {
                    String funderCode = quotaHandleResult.getUniteFunderCode();
                    Map<String, List<String>> contractRechargeMap = getContractRechargeInfo(stageOrder.getFund());
                    contractRechargeMap.forEach((key, contractTemplateCodeList) -> {
                        if (key.equals(funderCode)) {
                            initContractSignLog(stageOrder.getStageOrderNo(), stageOrder.getFund(), contractTemplateCodeList);
                        }
                    });
                }
            }

            //3.请求资方接口，回灌协议
            List<ContractParam> contractParamList = contractParamService.queryContractParam(stageOrder.getStageOrderNo(), stageOrder.getFund());
            if (contractParamList == null) {
                return;
            }
            //放款订单如果是首次授信，需要调资方接口回灌授信协议
            for (ContractParam contractParam : contractParamList) {
                //根据【contract_param】判断协议
                if (contractParam.getScenePeriod().contains(ScenePeriodsEnum.CREDIT_BANK_B.name())
                        || contractParam.getScenePeriod().contains(ScenePeriodsEnum.CREDIT_BANK_AS.name())) {
                    transfer(stageOrder, execDate, "1", creditInfo, type);
                }
                //回灌放款阶段的协议 【SNBANK.jkht通过SFTP模式，联合贷除借款协议之外的协议需要调用资方接口】
                boolean isLendPeriod = contractParam.getScenePeriod().contains(ScenePeriodsEnum.LEND_BANK_B.name())
                        || contractParam.getScenePeriod().contains(ScenePeriodsEnum.LEND_BANK_AS.name());
                if (isLendPeriod &&
                        (StringUtils.isNotBlank(quotaHandleResult.getUniteFlag()) && quotaHandleResult.getUniteFlag().equals("1"))) {
                    transfer(stageOrder, execDate, "2", creditInfo, type);
                }
            }
        } catch (Exception e) {
            log.warn("执行文件传输失败", e);
        }

    }

    /**
     * 请求资方接口获取已签约的协议，放到标准协议回灌的路径下
     * 规则：约定下载路径为：EsignRecharge_资方名称/协议名
     *
     * @param order
     * @param execDate
     * @param scenceType
     * @return
     */
    protected void transfer(StageOrder order, Date execDate, String scenceType, CreditInfo creditInfo, String type) {
        try {
            // fundgw扩展字段
            Map<String, Object> exts = Maps.newHashMap();
            exts.put("stageOrderNo", order.getStageOrderNo());
            exts.put("orderNo", order.getStageOrderNo());
            exts.put("applyNo", order.getTransSerial());
            exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
            exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
            exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
            exts.put("loanNo", order.getLoanReceiptNo());
            exts.put("scenceType", scenceType);
            exts.put("creditApplyNo", order.getCreditApplyNo());

            FileTransferNode node = FileTransferNode.builder()
                    .bizSerial(UuidUtils.getUuid())
                    .ext(exts)
                    .build();
            String req = JSON.toJSONString(node);
            ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_QUERY,
                    req, ObtainContractIdResp.class);
            if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)) {
                log.warn("{}已签约协议查询失败,fundgw请求参数：{}", order.getFund(), req);
            }

            if (Objects.nonNull(obtainContractIdResp.getRespJson())) {
                List<Map<String, Object>> authFileList = (List<Map<String, Object>>) obtainContractIdResp.getRespJson().get("authFileList");
                Map<String, Object> contractRechargeTypeMap = getContractRechargeType(order.getFund());
                for (Map<String, Object> authFile : authFileList) {
                    String fileType = Optional.ofNullable(authFile).map(map -> map.get("fileType")).map(Object::toString).orElse(null);
                    if (StringUtils.isNotBlank(fileType)
                            && (contractRechargeTypeMap != null && !contractRechargeTypeMap.containsKey(fileType))) {
                        continue;
                    }
                    //如果协议是日常回灌，如果OSS上存在该文件 则无需重复调资方接口下载文件
                    if (this.doesObjectExist(fileType, order, creditInfo, type, contractRechargeTypeMap)) {
                        continue;
                    }
                    exts.put("authFile", authFile);
                    FileTransferNode transferNode = FileTransferNode.builder()
                            .bizSerial(UuidUtils.getUuid())
                            .ext(exts)
                            .build();
                    String downLoadReq = JSON.toJSONString(transferNode);
                    ObtainContractIdResp downloadResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_DOWN,
                            downLoadReq, ObtainContractIdResp.class);
                    if (!Objects.equals(downloadResp.getStatus(), StatusEnum.SUCCESS)) {
                        log.warn("{}执行文件传输失败,fundgw请求参数：{}", order.getFund(), downLoadReq);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("执行文件传输失败", e);
        }
    }

    /**
     * 判断OSS上是否存在文件
     * 【按订单重拉的无需判断，需重复请求filegw覆盖原文件[避免文件损坏的情况]；日常增量订单若OSS上存在文件则无需重复下载文件】
     *
     * @param fileType   文件类型
     * @param order      订单信息
     * @param creditInfo 授信信息
     * @param type       1.按订单补回灌；2.日常增量回灌
     * @return
     */
    private boolean doesObjectExist(String fileType, StageOrder order, CreditInfo creditInfo,
                                    String type, Map<String, Object> contractRechargeTypeMap) {
        if (Objects.equals(type, "1") || !contractRechargeTypeMap.containsKey(fileType)) {
            return false;
        }
        List<String> templateCodeList = (List<String>) contractRechargeTypeMap.get(fileType);
        CommonEsignRechargeBo commonEsignRechargeBo = CommonEsignRechargeBo.builder()
                .bank(order.getFund())
                .contractTemplateCode(templateCodeList.get(0))
                .shuheFileName(null)
                .stageOrderNo(order.getStageOrderNo())
                .bizDate(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD)).build();
        boolean existFile = contractRechageFileOperateService.doesObjectExist(commonEsignRechargeBo, order, creditInfo);
        return existFile;
    }

    /**
     * 初始化【contract_sign_log】表数据，兼容标准的协议回灌流程
     *
     * @param orderNo
     * @param bank
     * @param templateCodeList
     */
    public void initContractSignLog(String orderNo, String bank, List<String> templateCodeList) {
        if (CollectionUtils.isEmpty(templateCodeList)) {
            return;
        }
        for (String templateCode : templateCodeList) {
            List<ContractSignLog> csLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(orderNo, templateCode);
            if (csLogs == null || csLogs.size() == 0) {
                ContractSignLog contractSignLog = new ContractSignLog();
                contractSignLog.setStageOrderNo(orderNo);
                contractSignLog.setContractType(templateCode);
                contractSignLog.setContractStatus(ESignStateEnum.INIT.name());
                contractSignLog.setConrtactSignSuccessTime(new Date());
                contractSignLog.setFund(bank);

                List<Map<String, String>> pathlist = commonConfigs.getContractS3PathConfig().get(bank);
                log.info("bulidContractInfoList_pathlist=,{}", JSONObject.toJSONString(pathlist));
                if (pathlist != null) {
                    contractSignLog.setContractPath(pathlist.get(0).get(templateCode));
                }
                contractSignLogService.insertSelective(contractSignLog);
            }
        }
    }

    /**
     * 获取除场景规则之外的差异化协议模板code
     *
     * @param bank
     * @return
     */
    private Map<String, List<String>> getContractRechargeInfo(String bank) {
        Map<String, List<String>> contractRechage = (Map<String, List<String>>) Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("contractRechage"))
                .orElse(null);

        return contractRechage;
    }

    /**
     * 获取差异化协议的起始回灌时间
     *
     * @param bank
     * @return
     */
    private String getContractRechargeStartDate(String bank) {

        String contractRechageStartDate = (String) Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("contractRechageStartDate"))
                .orElse(null);
        return contractRechageStartDate;
    }

    /**
     * 获取需要通过接口下载的协议类型，避免无效调用下载接口
     *
     * @param bank
     * @return
     */
    private Map<String, Object> getContractRechargeType(String bank) {
        Map<String, Object> contractRechargeTypeList = (Map<String, Object>) Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("contractRechargeType"))
                .orElse(null);
        return contractRechargeTypeList;
    }
}