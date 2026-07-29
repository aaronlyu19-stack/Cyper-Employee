package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-02-11.
 */
@Slf4j
@Service
public class AfterCreditAndLendUploadProcess extends AutoNameProcess<FileTransferBo> {

    private static final String UPLOAD_POST_LOAN = "fundcore_upload_post_loan";

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> processContext, FileTransferBo fileGenBo) {
        FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
        FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory
                .getSupportService(fileGenType);

        try {
            List<String> serialNo = fileGenAndTransferFlowService.getGenInfos(fileGenBo.getBank(), fileGenBo.getExecDate());
            if (CollectionUtils.isNotEmpty(serialNo)) {
                List<BfFlowParam> bfFlowParams;
                BizSupportEnum businessType;
                switch (fileGenType) {
                    case CREDITIMAGEFILE:
                        businessType = BizSupportEnum.UPLOAD_IMAGES_FILE;
                        break;
                    case CREDITCONTRACTUPLOAD:
                        businessType = BizSupportEnum.UPLOAD_CREDIT_FILE;
                        break;
                    case LOANCONTRACTUPLOAD:
                        businessType = BizSupportEnum.UPLOAD_LEND_FILE;
                        break;
                    default:
                        throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG);
                }
                bfFlowParams = buildBizFlow(serialNo,businessType,fileGenBo);
                bizFlowFactory.createBizFlowBatch(bfFlowParams);
            }
        } catch (Exception e) {
            log.warn("执行贷后文件上传异常:",e);
            return createPausedProcessResult("执行贷后文件上传异常");
        }
        return createSuccessProcessResult();
    }

    private List<BfFlowParam> buildBizFlow(List<String> serialNo, BizSupportEnum businessType, FileTransferBo fileGenBo) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<BfFlowParam> bfFlowParams = Lists.newArrayList();
        for (String applyNo : serialNo) {
            Map<String, Object> facts = new HashMap<>(1);
            LendForm lendForm = new LendForm();
            LendProcessParam lendProcessParam = new LendProcessParam();
            String type;
            if (businessType.equals(BizSupportEnum.UPLOAD_CREDIT_FILE) || businessType.equals(BizSupportEnum.UPLOAD_IMAGES_FILE)) {
                CreditInfo info = creditInfoService.getCreditInfoByRsv1(applyNo);
                lendForm.setUid(info.getUid());
                //兼容逻辑
                lendForm.setStageOrderNo("");
                lendProcessParam.setApplyNo(applyNo);
                type = businessType.equals(BizSupportEnum.UPLOAD_CREDIT_FILE) ? "CREDIT_" : "IMAGES_";
                facts.put(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.SUCCESS);
                if(contractTransitService.contractMigrateFundSwitch(fileGenBo.getBank())){
                    StageOrder stageOrder = stageOrderService.selectOrderByUidAndBizSerial(info.getUid(),info.getRsv3());
                    lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
                    lendForm.setCreditCardNo(stageOrder.getLendCardNo());
                    lendForm.setDebitCardNo(stageOrder.getLendCardNo());
                    //设置协议传输节点，衔接标准协议流程
                    facts.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
                    facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
                    facts.put(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
                }
            } else {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(applyNo);
                lendForm.setUid(order.getUid());
                lendForm.setStageOrderNo(applyNo);
                lendForm.setAmount(order.getAmount());
                lendForm.setCreditCardNo(order.getLendCardNo());
                lendForm.setDebitCardNo(order.getLendCardNo());
                lendForm.setTotalStage(order.getTotalStage());
                lendForm.setAssetId(order.getAssetId());
                lendProcessParam.setApplyNo(order.getTransSerial());
                type = "LEND_";
                if(contractTransitService.contractMigrateFundSwitch(fileGenBo.getBank())){
                    //设置协议传输节点，衔接标准协议流程
                    facts.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
                    facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
                    facts.put(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
                }
            }
            lendForm.setBank(bank);
            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendProcess(lendProcessParam)
                    .bizSupport(businessType)
                    .bank(bank)
                    .lendForm(lendForm)
                    .dataJson(new JSONObject())
                    .build();
            StringBuilder builder = new StringBuilder(applyNo);
            String seqNo = sequenceUtil.getSequenceValue();
            builder.append("_").append(type).append(seqNo);
            String bizSerial = builder.toString();
            BfFlowParam param = BfFlowParam.builder().bsKey(UPLOAD_POST_LOAN).bizSerial(bizSerial)
                    .bo(lendTransBo).facts(facts)
                    .build();
            bfFlowParams.add(param);
        }
        return bfFlowParams;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
