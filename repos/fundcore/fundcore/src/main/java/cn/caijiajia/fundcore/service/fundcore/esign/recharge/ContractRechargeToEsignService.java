package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.contract.common.req.ContractNeedRechargeQueryReq;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ContractRechargeEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.service.standard.infoupload.build.AbstractSubFileTransferReqBuilder;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ContractRechargeToEsignService extends AbstractSubFileTransferReqBuilder {
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private List<IEsignDownLoadService> esignDownLoadServices;

    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;


    //待回灌的协议状态
    private static List rechargeStatuslist = Lists.newArrayList("0", "1");

    /**
     * 协议回灌
     *
     * @param orderNo  订单号
     * @param bank     资方
     * @param execDate 执行日期
     * @param type     类型 【1.通过订单号或OSS文件执行回灌，2.日常增量协议回灌】
     * @return 是否回灌完成
     */
    public boolean rechargeContract(String orderNo, String bank, Date execDate, String type) {
        // 根据订单号，调用网关进行文件下载
        List<IEsignDownLoadService> esignDownLoadServiceList = ServiceSupportUtils.getServices(esignDownLoadServices, BankEnum.valueOf(bank));
        if (!CollectionUtils.isEmpty(esignDownLoadServiceList)) {
            // 该资方无需推送客户信息接口
            esignDownLoadServiceList.get(0).rechargeEsignDownLoad(orderNo, execDate, type);
        }

        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        List<String> contratcList = commonConfigs.getCreditContratcRecharge();
        if (contratcList.contains(bank)
                && StageOrderStatus.FAILED.name().equals(stageOrder.getFundStatus())
                && checkCreditInfo(creditInfo, stageOrder)) {
            log.info("ContractRechargeToEsignService_contractList-授信失败不存在需要回灌待协议，{}", orderNo);
            return true;
        }
        //从协议系统获取待回灌协议
        List<ContractSignLog> contractSignLogList = contractSignLogService.queryContractSignLogByStatus(orderNo, ESignStateEnum.INIT.name());
        List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> contractList = convertContractInfoList(contractSignLogList, stageOrder,type);
        if (contractList.isEmpty()) {
            //contract_sign_log没有记录，调用【/contract/needRechargeContract】接口兜底
            contractList = getRechargeContractlist(stageOrder);
        }
        if (contractList == null) {
            log.info("ContractRechargeToEsignService_contractList回灌协议调用协议系统异常，{}", orderNo);
            return false;
        }
        if (contractList.isEmpty()) {
//            log.info("ContractRechargeToEsignService_contractList不存在需要回灌待协议，{}", orderNo);
            if (!BankEnum.PSBCXJ.name().equals(stageOrder.getFund())) {
                List<ContractSignLog> contractSignLogs = contractSignLogService.queryContractSignLogByStatus(orderNo, ESignStateEnum.INIT.name());
                if (!CollectionUtils.isEmpty(contractSignLogs)) {
                    contractSignLogs.stream().forEach(contractSignLog1 -> {
                        //更新回灌协议状态
                        ContractSignLog contractSignLog = new ContractSignLog();
                        contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
                        contractSignLogService.updateContractSignLogByOrderNo(stageOrder.getStageOrderNo(), contractSignLog1.getContractType(), contractSignLog);
                    });
                }
            }
            return true;
        }
        // 判断协议是否已回灌完成
        List<ContractRechargeReq.ContractInfo> contractInfoList = bulidContractInfoList(contractList, stageOrder, creditInfo, bank);
        //通知Esign协议协议回灌结果
        return pushContractToEsign(contractInfoList, stageOrder);
    }

    /**
     * 封装需要回灌的协议参数，绕过【/contract/needRechargeContract】接口
     *
     * @param contractSignLogList 待回灌的协议列表
     * @param stageOrder 订单信息
     * @param type 类型 【1.通过订单号或OSS文件执行回灌，2.日常增量协议回灌】
     * @return 需要回灌的协议参数
     */
    private List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> convertContractInfoList(List<ContractSignLog> contractSignLogList
            ,StageOrder stageOrder,String type) {
        List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> contractInfoList = new ArrayList<>();
        contractSignLogList.forEach(contractSignLog -> {
            if (org.apache.commons.lang3.StringUtils.isNotBlank(contractSignLog.getContractPath()) && stageOrder.getFund().equals(contractSignLog.getFund())) {
                ContractNeedRechargeQueryResp.ContractNeedRechargeInfo contractNeedRechargeInfo = new ContractNeedRechargeQueryResp.ContractNeedRechargeInfo();
                contractNeedRechargeInfo.setShuheFileName(contractSignLog.getContractPath());
                contractNeedRechargeInfo.setTemplateCode(contractSignLog.getContractType());
                contractInfoList.add(contractNeedRechargeInfo);
            }
        });
        //增量的日常协议回灌不取confplus需要回灌的协议配置
        if(!contractInfoList.isEmpty() || type.equals(ContractRechargeEnum.RECHARGE_BY_DAY.getCode())){
            return contractInfoList;
        }
        //存量的根据订单或者OSS协议回灌补偿，可以通过资方、资金包查询需要回灌的协议（基于confplus需要回灌的协议）
        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());
        if(!CollectionUtils.isEmpty(rechargedEsigns)){
            rechargedEsigns.forEach(bankEsignInfo -> {
                try {
                    //根据资方判断需要回灌的协议，封装参数，绕过【/contract/needRechargeContract】接口
                    List<Map<String, String>> pathlist = commonConfigs.getContractS3PathConfig().get(stageOrder.getFund());
                    if (pathlist != null && pathlist.get(0).get(bankEsignInfo.getTemplateCode()) != null) {
                        ContractNeedRechargeQueryResp.ContractNeedRechargeInfo contractNeedRechargeInfo = new ContractNeedRechargeQueryResp.ContractNeedRechargeInfo();
                        contractNeedRechargeInfo.setShuheFileName(pathlist.get(0).get(bankEsignInfo.getTemplateCode()));
                        contractNeedRechargeInfo.setTemplateCode(bankEsignInfo.getTemplateCode());
                        contractInfoList.add(contractNeedRechargeInfo);
                    }
                } catch (Exception e) {
                    log.warn("封装需要回灌的协议参数失败", e);
                }
            });
        }
        return contractInfoList;
    }

    /**
     * 检查授信信息
     *
     * @param creditInfo 授信信息
     * @param stageOrder 订单信息
     * @return 授信成功返回false，其他情况返回true
     */
    private boolean checkCreditInfo(CreditInfo creditInfo, StageOrder stageOrder) {
        List<IEsignDownLoadService> services = ServiceSupportUtils.getServices(esignDownLoadServices, BankEnum.valueOf(stageOrder.getFund()));
        if (!CollectionUtils.isEmpty(services)) {
            return services.get(0).checkCreditInfo(creditInfo, stageOrder);
        }
        return creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus());
    }

    /**
     * @param stageOrder
     * @param bank
     * @return
     */
    public List<ContractRechargeReq.ContractInfo> bulidContractInfoList(List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> contractList, StageOrder stageOrder, CreditInfo creditInfo, String bank) {
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        contractList.stream().map(contractRecharge -> {
            //待回灌协议初始化
            InitContractSignLog(stageOrder.getStageOrderNo(), bank, contractRecharge.getTemplateCode());
            //获取S3协议文件路径
            String fileName = getContractFilePath(stageOrder, bank, contractRecharge, creditInfo);
            if (Objects.isNull(fileName)) {
                fileName = getS3FilePath(stageOrder, bank, contractRecharge.getTemplateCode(), creditInfo);
            }
//            log.info("bulidContractInfoList-fileName,{}", fileName);
            if (fileName != null && s3Service.doesObjectExist(bucketName, fileName)) {
                ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
                contractInfo.setFilePath(fileName);
                contractInfo.setTemplateCode(contractRecharge.getTemplateCode());
                contractInfoList.add(contractInfo);
            }
            return true;
        }).collect(toList());

        if (contractInfoList.size() < contractList.size()) {
//            log.info("bulidContractInfoList已在S3的协议contractInfoList,{},{},{}", JSONObject.toJSONString(contractInfoList), JSONObject.toJSONString(contractList), stageOrder.getStageOrderNo());
            return null;
        }
        return contractInfoList;
    }

    /**
     * 拼接资方文件路径
     *
     * @param stageOrder
     * @param bank
     * @param templateCode
     * @param creditInfo
     * @return
     */
    public String getS3FilePath(StageOrder stageOrder, String bank, String templateCode, CreditInfo creditInfo) {
        // 约定下载路径为：EsignRecharge_资方名称/协议名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.ESIGN_RECHARGE_PATH, bank)).append("/");
        List<Map<String, String>> pathlist = commonConfigs.getContractS3PathConfig().get(bank);
        String s3path = null;
//        log.info("bulidContractInfoList_pathlist=,{}", JSONObject.toJSONString(pathlist));
        if (pathlist != null) {
            s3path = pathlist.get(0).get(templateCode);
        }
        if (s3path != null) {
            LendForm lendForm = new LendForm();
            lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            lendForm.setUid(stageOrder.getUid());
            lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
            lendForm.setBizSerial(UUID.randomUUID().toString());
            LendTransBo lendTransBo = LendTransBo.builder()
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .lendForm(lendForm)
                    .lendProcess(LendProcessParam.builder()
                            .creditApplyNo(getCreditApplyNo(stageOrder) != null ? getCreditApplyNo(stageOrder) : creditInfo.getRsv1())
                            .applyNo(stageOrder.getTransSerial())
                            .loanNo(stageOrder.getLoanReceiptNo())
                            .registerNo(getRegisterNo(stageOrder))
                            .build())
                    .build();
            getProperties(lendTransBo);
            fileNameBuilder.append(resolveValue(s3path));
            return fileNameBuilder.toString();
        }
        return null;
    }

    /**
     * 拼接资方文件路径
     *
     * @param stageOrder
     * @param bank
     * @param contractNeedRechargeInfo
     * @param creditInfo
     * @return
     */
    public String getContractFilePath(StageOrder stageOrder, String bank, ContractNeedRechargeQueryResp.ContractNeedRechargeInfo contractNeedRechargeInfo, CreditInfo creditInfo) {
        // 约定下载路径为：EsignRecharge_资方名称/协议名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.ESIGN_RECHARGE_PATH, bank)).append("/");
        String s3path = null;
//        log.info("getContractFilePath_pathlist=,{}", JSONObject.toJSONString(contractNeedRechargeInfo));
        if (contractNeedRechargeInfo.getShuheFileName() != null) {
            s3path = contractNeedRechargeInfo.getShuheFileName();
        }
        if (s3path != null) {
            LendForm lendForm = new LendForm();
            lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            lendForm.setUid(stageOrder.getUid());
            lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
            lendForm.setBizSerial(UUID.randomUUID().toString());
            String creditApplyNo = getCreditApplyNo(stageOrder);
            if (creditInfo != null && org.apache.commons.lang3.StringUtils.isBlank(creditApplyNo)) {
                creditApplyNo = creditInfo.getRsv1();
            }
            LendTransBo lendTransBo = LendTransBo.builder()
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .lendForm(lendForm)
                    .lendProcess(LendProcessParam.builder()
                            .creditApplyNo(creditApplyNo)
                            .applyNo(stageOrder.getTransSerial())
                            .loanNo(stageOrder.getLoanReceiptNo())
                            .registerNo(getRegisterNo(stageOrder))
                            .build())
                    .build();
            getProperties(lendTransBo);
            if (stageOrder != null) {
                Optional.ofNullable(stageOrder).ifPresent(v -> setProperty("bankContractNo", v.getFundAccountNo()));
            }
            fileNameBuilder.append(resolveValue(s3path));
            return fileNameBuilder.toString();
        }
        return null;
    }

    /**
     * @param orderNo
     * @param bank
     * @param templateCode
     */
    public void InitContractSignLog(String orderNo, String bank, String templateCode) {
        List<ContractSignLog> csLogs = contractSignLogService.selectByStageOrderNoAndTemplateCode(orderNo, templateCode);
        if (csLogs == null || csLogs.size() == 0) {
            ContractSignLog contractLog = new ContractSignLog();
            contractLog.setStageOrderNo(orderNo);
            contractLog.setContractType(templateCode);
            contractLog.setContractStatus(ESignStateEnum.INIT.name());
            contractLog.setConrtactSignSuccessTime(new Date());
            contractLog.setFund(bank);
            contractSignLogService.insertSelective(contractLog);
        }
    }

    /**
     * 从协议系统获取待回灌协议
     *
     * @param stageOrder
     * @return
     */
    public List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> getRechargeContractlist(StageOrder stageOrder) {
        try {
            List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> rechargeList = new ArrayList<>();
            //从协议系统获取待回灌协议
            ContractNeedRechargeQueryReq contractNeedRechargeQueryReq = new ContractNeedRechargeQueryReq();
            contractNeedRechargeQueryReq.setBank(stageOrder.getFund());
            contractNeedRechargeQueryReq.setUid(stageOrder.getUid());
            contractNeedRechargeQueryReq.setAssetId(stageOrder.getAssetId());
            contractNeedRechargeQueryReq.setOrderNo(stageOrder.getStageOrderNo());
            ContractNeedRechargeQueryResp contractNeedRechargeQueryResp = contractFeignClient.queryNeedRechargeContract(contractNeedRechargeQueryReq);

            if (contractNeedRechargeQueryResp != null
                    && contractNeedRechargeQueryResp.getRechargeContractList() != null
                    && !contractNeedRechargeQueryResp.getRechargeContractList().isEmpty()) {
//                log.info("从协议系统获取待回灌协议,{}", JSONObject.toJSONString(contractNeedRechargeQueryResp.getRechargeContractList()));
                rechargeList = contractNeedRechargeQueryResp.getRechargeContractList().stream().filter(o -> rechargeStatuslist.contains(o.getStatus())).collect(toList());
                return rechargeList == null ? new ArrayList<>() : rechargeList;
            }
            return rechargeList;
        } catch (Exception e) {
            log.warn("contractFeignClient.queryContractInfo is error", e);
            return null;
        }
    }

    /**
     * 通知Esign协议回灌资方地址并更新回灌表状态
     *
     * @param contractInfoList
     * @param stageOrder
     * @return
     */
    public boolean pushContractToEsign(List<ContractRechargeReq.ContractInfo> contractInfoList, StageOrder stageOrder) {
        try {
            if (contractInfoList == null || contractInfoList.isEmpty()) {
                log.warn("ContractRechargeToEsignService拉取资方协议失败，待重试，{},{}", stageOrder.getStageOrderNo());
                return false;
            }
            // 推送回灌消息
            ContractCreatedResp contractCreatedResp = contractFeignClient.contractRecharge(
                    ContractRechargeReq.builder().orderNo(stageOrder.getStageOrderNo())
                            .uid(stageOrder.getUid())
                            .bucketName(bucketName)
                            .contractInfoList(contractInfoList).build());
//            log.info("ContractRechargeToEsignService协议系统接结果，{},{}", JSONObject.toJSONString(contractCreatedResp), stageOrder.getStageOrderNo());
            if (contractCreatedResp != null) {
                contractInfoList.stream().forEach(contractInfo -> {
                    //更新回灌协议状态
                    ContractSignLog contractSignLog = new ContractSignLog();
                    contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
                    contractSignLog.setContractPath(contractInfo.getFilePath());
                    contractSignLogService.updateContractSignLogByOrderNo(stageOrder.getStageOrderNo(), contractInfo.getTemplateCode(), contractSignLog);
                });

                // todo 联合贷协议需回灌给小贷，借款协议和担保协议，异步业务流处理
                OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
                if (jointLoanService.isJointLoan(orderExtendBo)) {
                    jointLoanService.executeContractNotify(stageOrder, BizSupportEnum.LEND, "contract", null);
                }

                return true;
            }
        } catch (Exception e) {
            log.warn("ContractRechargeToEsignService协议系统接收异常，待重试，{},{}", stageOrder.getStageOrderNo(), e);
        }
        return false;
    }

    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts) {
        return null;
    }

    private String getCreditApplyNo(StageOrder stageOrder) {
        try {
            if (Lists.newArrayList(BankEnum.MSFUND.name()).contains(stageOrder.getFund())) {
                return JSONObject.parseObject(stageOrder.getRespInfo()).getString("creditApplyNo");
            }
        } catch (Exception e) {
            log.warn("协议回灌获取授信流水号异常，{}", JSONObject.toJSONString(stageOrder));
        }
        return org.apache.commons.lang3.StringUtils.isNotBlank(stageOrder.getCreditApplyNo()) ? stageOrder.getCreditApplyNo() : null;
    }

    private String getRegisterNo(StageOrder stageOrder) {
        if (StringUtils.isEmpty(stageOrder.getLendCardNo())) {
            return null;
        }

        ValidationLog validationLog = validationLogService.querySuccessCardInfo(stageOrder.getUid(), stageOrder.getLendCardNo());
        if (validationLog == null) {
            return null;
        }
        return Optional.ofNullable(validationLog.getThirdPartyChannel()).orElse(null);
    }
}
