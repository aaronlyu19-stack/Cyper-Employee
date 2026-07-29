package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 放款失败处理节点
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 19:36
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_COMPLETE)
public class LendFailureProcess extends AutoNameProcess<LendTransBo> {

    private static final String U_ID_BACK = "u.%s.id.back";
    private static final String U_ID_FRONT = "u.%s.id.front";
    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";

    @Autowired
    private LendLogService lendLogService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;
    @Autowired
    private ContractTransitService contractTransitService;
    @Autowired
    private ContractSignLogService contractSignLogService;


    /**
     * 放款失败处理
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        WithdrawHandleResult withdrawHandleResult = lendTransBo.getLendProcess().getWithdrawHandleResult();
        // 放款失败，结束处理
        String reason = withdrawHandleResult != null ? withdrawHandleResult.getRetMsg() :
                quotaHandleResult != null ? quotaHandleResult.getRetMsg() : null;
        // 为了兼容资方不能创建放款订单时直接走放款失败process
        if (StringUtils.isBlank(reason) && lendTransBo.getLendProcess() != null) {
            FundLendOrderResp fundLendOrderResp = lendTransBo.getLendProcess().getFundLendOrderResp();
            reason = fundLendOrderResp == null
                    ? "" : String.format("%s : %s", fundLendOrderResp.getRetCode(), fundLendOrderResp.getRetMsg());
        }
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if(creditResult == null){
            lendTransBo.getLendProcess().setCreditResult(lendLogService.buildCreditApplyResult(lendForm));
        }
        if (StringUtils.isBlank(lendTransBo.getRejectPhase())) {
            lendTransBo.setRejectPhase(RejectPhaseEnum.LEND_FAILED_IN.name());
        }
        lendLogService.updateFailLendInfo(lendForm.getBizSerial(),
                lendForm.getStageOrderNo(),
                reason, lendTransBo);
        if (quotaHandleResult != null && quotaHandleResult.getAvailLimitAmt() != null && quotaHandleResult.getAvailLimitAmt() >= 0) {
            // 资方直接返回可用额度(厦门)
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo != null) {
                creditInfoService.updateCreditAvailableAmount(creditInfo, new BigDecimal(quotaHandleResult.getAvailLimitAmt()));
            }
        }
        lendLogService.sendMessage(lendForm, reason, lendTransBo.getApplyNo());
        Map<String, String> lendFailGenContractMap = configs.getLendFailGenContractMap();
        if (!MapUtils.isEmpty(lendFailGenContractMap)
                && lendFailGenContractMap.containsKey(lendTransBo.getBank()) && !lendTransBo.getInsideReject()) {
            lendTransBo.setFileTransferBo(getFileTransferProcess(lendTransBo));
            String needBizFlow = lendFailGenContractMap.get(lendTransBo.getBank());
            // 创建文件上传决策流，触发文件上传业务流
            if (StringUtils.isNotBlank(needBizFlow) && contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)) {
                //设置协议传输节点，衔接标准协议流程 [华通放款失败也需上传影像协议]
                processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
                processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
                processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
            }else if(StringUtils.isNotBlank(needBizFlow)){
                //华通放款失败也需上传影像协议
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), needBizFlow);
                bizFlowFactory.createBizFlow(needBizFlow, bizSerial, Maps.newHashMap(), lendTransBo);
            }
        }
        if (Objects.equals(lendForm.getBank(), BankEnum.ZAFR.name())) {
            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterLendFail(processContext);
        }

        deleteContractSignLog(lendTransBo);

        processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private FileTransferBo getFileTransferProcess(LendTransBo lendTransBo) {
        FileTransferBo fileTransferBo = new FileTransferBo();
        FileTransferNode fileTransferNode = null;
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        String bank = lendTransBo.getBank();
        Date date = stageOrderService.getStageOrderByStageOrderNoThrowError(lendTransBo.getStageOrderNo()).getBizDate();
        if (date == null) {
            date = new Date();
        }
        //解决影像参数缺失
        if (imagesFile == null) {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", lendTransBo.getUid());
            JSONObject jsonObject = obtainDataFlowService.obtainData(lendTransBo.getBank(), ObtainTypeEnum.UPDATE, params);
            imagesFile = new HashMap<>(jsonObject.size());
            imagesFile.put("bucketName", jsonObject.getString("bucketName"));
            imagesFile.put("idCardFont", jsonObject.getString("idCardFont"));
            imagesFile.put("idCardBack", jsonObject.getString("idCardBack"));
            JSONArray livePhotos = jsonObject.getJSONArray("livePhotos");
            int count = 1;
            for (int i = 0; i < livePhotos.size(); i++) {
                imagesFile.put("livePhoto" + count++, livePhotos.get(i).toString());
            }
            lendTransBo.setImageBucket(jsonObject.getString("bucketName"));
            lendTransBo.setImagesFile(imagesFile);
        }
        //桶名
        for (Map.Entry<String, String> entry : imagesFile.entrySet()) {
            String interfaceId = null;
            if (entry.getKey().equals("bucketName")) {
                continue;
            } else if (entry.getKey().equals("idCardFont")) {
                interfaceId = String.format(U_ID_FRONT, bank.toLowerCase());
            } else if (entry.getKey().equals("idCardBack")) {
                interfaceId = String.format(U_ID_BACK, bank.toLowerCase());
            } else if (entry.getKey().equals("livePhoto1")) {
                interfaceId = String.format(U_ID_LIVEPHOTO, bank.toLowerCase());
            } else {
                continue;
            }
            HashMap<String, Object> map = Maps.newHashMap();
            map.put("fileName", entry.getValue() + ".jpg");
            map.put("idNo", lendTransBo.getDataJson().getString("idCardNo") != null
                    ? lendTransBo.getDataJson().getString("idCardNo")
                    : obtainUserInfoService.getUserInfo(lendTransBo.getUid()).getIdentificationNo());
            map.put("execDt", DateUtils.dateToString(date, DateStyle.YYYYMMDD));
            map.put("applyNo", lendTransBo.getApplyNo());
            fileTransferNode = FileTransferNode.builder()
                    .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                    .interfaceId(interfaceId)
                    .fileName(entry.getValue())
                    .ext(map)
                    .next(fileTransferNode)
                    .build();
        }
        fileTransferBo.setFirst(fileTransferNode);
        return fileTransferBo;
    }

    private void deleteContractSignLog(LendTransBo lendTransBo){
        try{
            Map<String,Object> contractSignLogMap = lendTransBo.getContractSignLogMap();
            if(contractSignLogMap != null && !contractSignLogMap.isEmpty()){
                contractSignLogMap.forEach((k,v)->{
                    if(!isNeedRecharge(v.toString(),lendTransBo.getUid(),lendTransBo.getBank())){
                        contractSignLogService.deleteContractSignLogAfterLendFail(lendTransBo.getStageOrderNo(),k,lendTransBo.getBank());
                    }
                });
            }
        }catch (Exception e){
            log.warn("FundStandardLendFailureProcess协议处理异常,{}", e);
        }
    }

    private boolean isNeedRecharge(String rechargeScence,String uid,String bank){
        if(rechargeScence.equals(ContractSignEnum.LEND_FAIL_RECHARGE.name())){
            CreditInfoCondition creditInfoCondition = CreditInfoCondition.builder().uid(uid).bank(bank).build();
            CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(creditInfoCondition);
            if(Objects.nonNull(creditInfo)){
                return true;
            }
        }
        return false;
    }
}
