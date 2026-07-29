package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.bo.FileDownLoadBo;
import cn.caijiajia.fundcore.bo.common.AsynContractBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FuminGWCallBackService extends FoundConfigGwCallBackService {
    private static String FUMIN_LOAN_BIZKEY = "fumin_loan_contract";
    private static String FUMIN_CREDIT_BIZKEY = "fumin_credit_contract";

    @Override
    protected String getBank() {
        return "FUMIN";
    }

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucketName;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ValidationLogService validationLogService;


    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        String resultPath = fileGwNotifyReq.getResultPath();
        //判断路径
        if (resultPath.contains("PA")) {
            //做借款协议
            processLoan(fileGwNotifyReq);
        } else {
            if (resultPath.contains("LN")) {
                //授信协议
                processCredit(fileGwNotifyReq);
            } else {
                processPerson(fileGwNotifyReq);
            }
        }

        return RespCode.SUCCESS;
    }

    private void processPerson(FileGwNotifyReq fileGwNotifyReq) {
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        EsignConfig.BankEsignMapping fumin = eSignMappings.get(getBank());
        List<String> credit = fumin.getInterfaceId().stream().filter(value -> value.contains("person")).collect(Collectors.toList());
        //获取文件名 最近后置
        String resultPath = fileGwNotifyReq.getResultPath();
        int index = resultPath.lastIndexOf("/");
        if (index < 0) {
            index = 0;
        }
        List<String> split = Lists.newArrayList(Splitter.on(resultPath.substring(index, resultPath.length())).split("_"));
        if (split.size() != 2) {
            log.warn("非富民的个人合同 合同路径={}", fileGwNotifyReq.getResultPath());
            return;
        }

        String suffix = split.get(split.size() - 1).split("\\.")[0];
        String contractName = null;
        //从这里获取到后缀需要的合同类型
        for (String s : credit) {
            if (s.endsWith(suffix)) {
                contractName = s;
            }
        }
        if (StringUtils.isBlank(contractName)) {
            log.warn("确实对应的合同配置 文件路径={}", fileGwNotifyReq.getResultPath());
        }
        DbKeyThreadlocalStore.setBankThreadLocal(getBank());
        String value = split.get(0);
        ValidationLog validationLogByIdNo = validationLogService.getValidationLogByIdNo(value);
        if (validationLogByIdNo == null) {
            log.warn("不存在清单的合同 身份证={}", value);

        } else {
            //如果存在 正生成合同
            LendForm lendForm = new LendForm();
            lendForm.setBizSerial(validationLogByIdNo.getUid());
            lendForm.setUid(validationLogByIdNo.getUid());
            lendForm.setStageOrderNo(validationLogByIdNo.getUid());
            Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(getBank());
            FileDownLoadBo build = FileDownLoadBo.builder().bizSerial(validationLogByIdNo.getUid()).filePath(fileGwNotifyReq.getResultPath()).bucketName(bankgatewayBucketName).map(contractName).build();
            try {
                bizFlowFactory.createBizFlow(FUMIN_CREDIT_BIZKEY, validationLogByIdNo.getUid() + suffix, facts, AsynContractBo.builder()
                        .bizSerialKey(validationLogByIdNo.getUid())
                        .bank(getBank())
                        .contractName(Lists.newArrayList(contractName))
                        .lendForm(lendForm)
                        .fileDownLoadBos(Lists.newArrayList(build)).build());
            } catch (Exception e) {
                //忽略
            }
        }

    }

    private void processLoan(FileGwNotifyReq fileGwNotifyReq) {
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        Map<String, EsignConfig.BankEsignInfo> eSignInfos = eSignConfigs.getESignInfos();
        EsignConfig.BankEsignMapping fumin = eSignMappings.get(getBank());
        List<String> loan = fumin.getInterfaceId().stream().filter(value -> value.contains("loan")).collect(Collectors.toList());
        int size = 0;
        for (String interfaceId : fumin.getInterfaceId()) {
            EsignConfig.BankEsignInfo bankEsignInfo = eSignInfos.get(interfaceId);
            if (bankEsignInfo != null && bankEsignInfo.getNeedRecharge()) {
                size++;
            }
        }
        int finalSize = size;
        Splitter.on("/").split(fileGwNotifyReq.getResultPath()).forEach(value -> {
            if (value.contains("PA")) {
                String applyId = "";
                for (String s : Splitter.on("_").split(value)) {
                    if (s.contains("PA")) {
                        applyId = s.trim();
                    }
                }
                if (StringUtils.isBlank(applyId)) {
                    return;
                }
                //说明是借款号
                DbKeyThreadlocalStore.setBankThreadLocal(getBank());
                StageOrder stageOrderLoanReceiptNo = stageOrderService.getStageOrderLoanReceiptNo(applyId);
                if (stageOrderLoanReceiptNo == null) {
                    log.warn("不存在清单的合同 合同号={}", value);

                } else {
                    LendTransBo lendTransBo = stageOrderService.getLendTransBo(stageOrderLoanReceiptNo);
                    if (lendTransBo == null) {
                        log.warn("不存在借款信息可能数据已经被迁移 或者bizFlow版本不对");
                    } else {
                        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(getBank());
                        List<FileDownLoadBo> collect = loan.stream().map(interfaceId -> FileDownLoadBo.builder().bizSerial(stageOrderLoanReceiptNo.getStageOrderNo()).filePath(fileGwNotifyReq.getResultPath()).bucketName(bankgatewayBucketName).map(interfaceId).build()).collect(Collectors.toList());
                        try {
                            bizFlowFactory.createBizFlow(FUMIN_LOAN_BIZKEY, stageOrderLoanReceiptNo.getStageOrderNo() + "lend", facts, AsynContractBo.builder()
                                    .bizSerialKey(stageOrderLoanReceiptNo.getStageOrderNo())
                                    .bank(getBank())
                                    .contractName(loan)
                                    .mqSize(finalSize)
                                    .lendForm(lendTransBo.getLendForm())
                                    .fileDownLoadBos(collect).build());
                        } catch (Exception e) {
                            //忽略
                            log.warn("创建接口bizflow 合同号={}", value);
                        }
                    }

                }
            }
        });
    }

    private void processCredit(FileGwNotifyReq fileGwNotifyReq) {
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        EsignConfig.BankEsignMapping fumin = eSignMappings.get(getBank());
        List<String> credit = fumin.getInterfaceId().stream().filter(value -> value.contains("credit")).collect(Collectors.toList());
        Splitter.on("/").split(fileGwNotifyReq.getResultPath()).forEach(value -> {
            if (value.contains("LN")) {
                String applyId = "";
                //拆分出所需要的数据并且进行操作
                List<String> key = Lists.newArrayList(Splitter.on("_").split(value));
                for (String s : key) {
                    if (s.contains("LN")) {
                        applyId = s.trim();
                    }
                }
                String suffix = key.get(key.size() - 1).split("\\.")[0];

                if (StringUtils.isBlank(applyId)) {
                    return;
                }
                String contractName = null;
                //从这里获取到后缀需要的合同类型
                for (String s : credit) {
                    if (s.endsWith(suffix)) {
                        contractName = s;
                    }
                }
                if (StringUtils.isBlank(contractName)) {
                    log.warn("确实对应的合同配置 文件路径={}", fileGwNotifyReq.getResultPath());
                    return;
                }
                //说明是借款号
                DbKeyThreadlocalStore.setBankThreadLocal(getBank());
                CreditInfo creditInfoByApplyNo = creditInfoService.getCreditInfoByCreditNo(applyId);
                if (creditInfoByApplyNo == null) {
                    log.warn("不存在清单的合同 合同号={}", value);

                } else {
                    //如果存在 正生成合同
                    StageOrder stageOrder = stageOrderService.fistStageOrderById(creditInfoByApplyNo.getUid());
                    LendForm lendForm = new LendForm();
                    lendForm.setBizSerial(creditInfoByApplyNo.getUid());
                    lendForm.setUid(creditInfoByApplyNo.getUid());
                    lendForm.setStageOrderNo(creditInfoByApplyNo.getUid());
                    Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(getBank());
                    FileDownLoadBo build = FileDownLoadBo.builder().bizSerial(stageOrder.getStageOrderNo()).filePath(fileGwNotifyReq.getResultPath()).bucketName(bankgatewayBucketName).map(contractName).build();
                    try {
                        bizFlowFactory.createBizFlow(FUMIN_CREDIT_BIZKEY, stageOrder.getStageOrderNo() + suffix, facts, AsynContractBo.builder()
                                .bizSerialKey(stageOrder.getStageOrderNo())
                                .bank(getBank())
                                .contractName(Lists.newArrayList(contractName))
                                .lendForm(lendForm)
                                .fileDownLoadBos(Lists.newArrayList(build)).build());
                    } catch (Exception e) {
                        //忽略
                    }
                }
            }
        });
    }
}
