package cn.caijiajia.fundcore.service.fundcore.contract.upload.impl;


import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.ContractSignLogMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferAssembleService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 中原银行新-文件重传
 */
@Slf4j
@Service
public class ZyBankFileUploadService {

    @Autowired
    private FileTransferService fileTransferService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private ContractSignLogMapper contractSignLogMapper;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ESignTransferAssembleService eSignTransferAssembleService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainDataService obtainDataService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ContractLogService contractLogService;

    public void reFileUpLoadByDate(Date date, String contractType) {
        try {
            ContractSignLogExample example = new ContractSignLogExample();
            example.createCriteria().andContractStatusEqualTo(ESignStateEnum.INIT.name())
                    .andContractTypeEqualTo(contractType)
                    .andCreatedAtLessThan(date);
            List<ContractSignLog> contractSignLogs = contractSignLogMapper.selectByExample(example);
            if (!CollectionUtils.isEmpty(contractSignLogs)) {
                List<LendTransBo> nodes = contractSignLogs.stream()
                        .map(contractSignLog -> buildTransNode(contractSignLog.getStageOrderNo()))
                        .filter(transferNode -> transferNode != null)
                        .collect(toList());
                if (CollectionUtils.isEmpty(nodes)) {
                    log.warn("中原银行无补传合同！");
                    return;
                }
                for (LendTransBo lendTransBo : nodes) {
                    String bizSerial = "ZYBANKRE" + sequenceUtil.getSequenceValue();
                    //需要在借款成功后生成担保协议的资方，新启动process。生成担保协议
                    Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
                    if (!MapUtils.isEmpty(lendSuccessGenContractMap)
                            && lendSuccessGenContractMap.containsKey(BankEnum.ZYBANK.name())) {
                        // 新配置
                        String needBizFlow = lendSuccessGenContractMap.get(BankEnum.ZYBANK.name());
                        bizFlowFactory.runBizFlow(BankEnum.ZYBANK.name(), needBizFlow, bizSerial, Maps.newHashMap(), lendTransBo);
                    }
                }
            }

        } catch (Exception e) {
            log.warn("中原银行新-文件重传输失败", e);
        }
    }

    public void reFileUpLoadByOrder(String order) {
        try {
            if (StringUtils.isNotEmpty(order)) {
                LendTransBo lendTransBo = buildLendTransBo(order);
                FileTransferNode node = eSignTransferAssembleService.transfer(lendTransBo, "reUploadContract");
                while (node != null) {
                    log.info("中原银行新-文件重传输node:{}", JSONObject.toJSONString(node));
                    FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
                    if (result.getStatus() == StatusEnum.SUCCESS) {
                        node = node.getNext();
                    } else {
                        log.info("中原银行新-文件重传输失败,order:{}", order);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("中原银行新-文件重传输失败", e);
        }
    }

    private LendTransBo buildTransNode(String stageOrderNo) {
        String bizSerial = stageOrderNo + "_fundcore_aibank_upload_lend_esign";
        List<BfProcessInfo> bfProcessInfoList = bfFlowService.queryBfProcessBySerialAndProcessBeanName(bizSerial, "esignEntranceProcess");
        if (!CollectionUtils.isEmpty(bfProcessInfoList)) {
            BfProcessInfo bfProcessInfo = bfProcessInfoList.get(0);
            if (bfProcessInfo.getParam() != null && bfProcessInfo.getParam().contains("LendTransBo")) {
                String param = String.valueOf(JSONObject.parseObject(bfProcessInfo.getParam()).get("value"));
                LendTransBo lendTransBo = JSONObject.parseObject(param, LendTransBo.class);
                return lendTransBo;
            }
        }
        //LendTransBo lendTransBo = buildLendTransBo(stageOrderNo);
        //return eSignTransferAssembleService.transfer(lendTransBo, "reUploadContract");
        return null;
    }

    private LendTransBo buildLendTransBo(String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        UserApplyInfoResp userInfo = obtainDataService.getUserInfo(stageOrder.getUid());
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setAssetId(BankEnum.ZYBANK.name());
        lendForm.setStageOrderNo(orderNo);
        lendForm.setUid(stageOrder.getUid());
        lendForm.setBizSerial(stageOrder.getBizSerial());
        lendForm.setCreditTime(stageOrder.getCreatedAt());
        lendForm.setIdNo(userInfo.getIdentificationNo());
        lendTransBo.setBank(BankEnum.ZYBANK.name());
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        lendTransBo.setLendForm(lendForm);
        lendTransBo.setLendProcess(LendProcessParam.builder().creditApplyNo(stageOrder.getTransSerial()).lendResult(QuotaHandleResult.builder().applyNo(stageOrder.getTransSerial()).actualLendDt(stageOrder.getBizDate()).build()).build());
        return lendTransBo;
    }

    public void uploadDbhtFile(Date startDate, Date endDate) {
        try {
            Date execDate = startDate;
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andMerchDateGreaterThanOrEqualTo(execDate).andTransTypeEqualTo("UPLOAD_DBHT");
            List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
            if (CollectionUtils.isNotEmpty(transLogs)) {
                List<Date> merchDates = Lists.transform(transLogs, TransLog::getMerchDate);
                execDate = Collections.max(merchDates);
                execDate = DateUtils.addDay(execDate, 1);
                log.info("中原银行新-担保合同上传execDate:{}", DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD));
            }

            if (DateUtils.compareDate(execDate, endDate) < 1) {
                String bizSerial = "ZYBANK_DBHT_" + sequenceUtil.getSequenceValue();
                FileTransferBo bo = FileTransferBo.builder().bank(BankEnum.ZYBANK.name()).execDate(execDate).build();
                String bsKey = configs.getUploadPostLoanStatusBzKey().get(BankEnum.ZYBANK.name());
                bizFlowFactory.runBizFlow(BankEnum.ZYBANK.name(), bsKey, bizSerial, Maps.newHashMap(), bo);
            } else {
                log.info("中原银行新-担保合同上传execDate:{}大于endDate:{}不执行", DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD), DateUtils.dateToString(endDate, DateStyle.YYYY_MM_DD));
            }
        } catch (Exception e) {
            log.warn("中原银行新-担保合同上传失败", e);
        }
    }

    public void uploadDbhtFile(Date execDate) {
        try {
            String bizSerial = "ZYBANK_DBHT_" + sequenceUtil.getSequenceValue();
            FileTransferBo bo = FileTransferBo.builder().bank(BankEnum.ZYBANK.name()).execDate(execDate).build();
            String bsKey = configs.getUploadPostLoanStatusBzKey().get(BankEnum.ZYBANK.name());
            bizFlowFactory.runBizFlow(BankEnum.ZYBANK.name(), bsKey, bizSerial, Maps.newHashMap(), bo);
        } catch (Exception e) {
            log.warn("中原银行新-担保合同上传失败", e);
        }
    }

    public void uploadDbhtFileByOrderNo(String orderNo) {
        try {
            LendForm lendForm = LendForm.builder().stageOrderNo(orderNo).build();
            LendTransBo lendTransBo = LendTransBo.builder().bank(BankEnum.ZYBANK.name())
                    .lendForm(lendForm).build();
            FileTransferNode headNode = transfer(lendTransBo);
            FileTransferBo bo = FileTransferBo.builder().bank(BankEnum.ZYBANK.name()).first(headNode).build();
            String bizSerial = "BATCH" + UUID.randomUUID().toString();
            String bsKey = configs.getContractUploadBsKey().get(BankEnum.ZYBANK.name());
            bizFlowFactory.runBizFlow(BankEnum.ZYBANK.name(), bsKey, bizSerial, Maps.newHashMap(), bo);
        } catch (Exception e) {
            log.warn("中原银行新-担保合同上传失败", e);
        }
    }

    public FileTransferNode transfer(LendTransBo lendTransBo) {
        FileTransferNode fileTransferNode = null;
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        String esignCode = "zybank.dbht.contract";
        EsignConfig.BankEsignInfo bankEsignInfo = eSignConfigs.getESignInfos().get(esignCode);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder != null) {
            ContractLog contractLog = contractLogService.queryContractLogByState(orderNo, bankEsignInfo.getTemplateCode(), ESignStateEnum.SUCCESS.name());
            if (contractLog != null) {
                Map<String, Object> exts = Maps.newHashMap();
                exts.put("applyNo", stageOrder.getTransSerial() != null ? stageOrder.getTransSerial() : null);
                exts.put("cashDate", DateUtils.dateToString(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date(), DateStyle.YYYYMMDD));
                exts.put("stageOrderNo", stageOrder.getStageOrderNo());
                fileTransferNode = FileTransferNode.builder()
                        .bizSerial(UUID.randomUUID().toString())
                        .interfaceId(bankEsignInfo.getFileGwTransferId())
                        .fileName(contractLog.getS3Path())
                        .ext(exts)
                        .build();
            }else{
                log.info("中原银行dbht未查到订单:{} 对应的担保合同",orderNo);
            }
        }
        return fileTransferNode;
    }
}
