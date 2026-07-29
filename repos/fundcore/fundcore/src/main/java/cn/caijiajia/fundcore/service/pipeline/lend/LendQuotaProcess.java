package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.QuotaHandleServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.LEND_REDIS_SUFFIX;

/**
 * 额度支用process
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:10
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_APPLY)
public class LendQuotaProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageService stageService;
    @Autowired
    private QuotaHandleServiceFactory quotaHandleServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private UploadDataService uploadDataService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    /**
     * 额度支用
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 防重复请求: Redis缓存判断是否已经执行过放款请求(缓存7天)
        String redisKey = String.join("_", lendTransBo.getBizSerial(), LEND_REDIS_SUFFIX);
        if (redisSerivce.setIfAbsent(redisKey, String.valueOf(System.currentTimeMillis()), 7, TimeUnit.DAYS)) {
            log.info("放款申请发起,设置Redis幂等值成功,key={}", redisKey);
        } else {
            // 设置失败,表明已经请求过
            log.info("Redis中已存在该订单放款申请记录，不可重发放款申请,key={}", redisKey);
            return createErrorProcessResult("Redis中已存在该订单放款申请记录，不可重发放款申请,key=" + redisKey);
        }

        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        String bankSupport = lendForm.getBank();
        //针对资方生成申请号，建议直接拿授信返回结果中的
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        QuotaHandleResult result;
        String applyNo = null;
        //文件流
        UploadFaceImageInfoBo uploadFaceImageInfoBo = null;



        try {
            // 设置process暂停时间
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.LEND_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            if (null != lendTransBo.getLendProcess() && StringUtils.isNotBlank(lendTransBo.getLendProcess().getApplyNo())) {
                applyNo = lendTransBo.getLendProcess().getApplyNo();
            } else {
                // 生成并保存资方放款申请号
                applyNo = sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.LEND);
            }
            if (!Strings.isNullOrEmpty(applyNo)) {
                lendTransBo.getLendProcess().setApplyNo(applyNo);
                stageService.saveTransSerialByBizSerial(lendForm.getBizSerial(), applyNo);
            }

            if (configs.getCreditNeedToUploadPicIo().contains(bankSupport)) {
                uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                        .bank(lendForm.getBank())
                        .idCard(lendTransBo.getLendProcess().getIdCard())
                        .name(lendTransBo.getLendProcess().getCustName())
                        .build();
                uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);
            }

            Optional.ofNullable(lendTransBo.getAccessToken()).ifPresent(token -> lendTransBo.getDataJson().put(TOKEN, token));

            IQuotaHandleService quotaHandleService = quotaHandleServiceFactory
                    .getService(bankSupport);
            Date lendApplyTime = new Date();
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(!Strings.isNullOrEmpty(applyNo) ? applyNo : creditResult.getApplyNo())
                    .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount()).uid(uid).bank(bankSupport).dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .uploadFaceImageInfoBo(uploadFaceImageInfoBo)
                    .transferReq(lendTransBo.getTransferSeq())
                    .applyDt(lendApplyTime)
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    // 分期乐先生成订单号，再申请放款
                    .fundOrderNo(lendTransBo.getLendProcess().getFundLendOrderResp() == null ? "" : lendTransBo.getLendProcess().getFundLendOrderResp().getFundOrderNo())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .build();
            lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
            if (creditResult != null) {
                quotaHandleInfoBo.setCreditNo(creditResult.getCreditNo());
            }

            // 额度支用
            result = quotaHandleService.handleQuota(lendForm, quotaHandleInfoBo);

            //jdgoldbar放款申请失败处理
            if (BankEnum.JDGOLDBAR.name().equals(lendForm.getBank())){
                if (result !=null && StatusEnum.PROCESS == result.getStatus()){
                    result.setApplyNo(applyNo);
                }else {
                    if (result == null){
                        lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().orderNo(orderNo).applyNo(applyNo).retCode("99999").retMsg("与资方通讯失败").build());
                    }else {
                        lendTransBo.getLendProcess().setLendResult(
                                QuotaHandleResult.builder().orderNo(orderNo).applyNo(applyNo).retCode(result.getRetCode())
                                        .retMsg(result.getRetMsg()).status(StatusEnum.FAIL).build());
                    }
                    processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                    return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                }
            }

            // 支用结果为null时，默认为未明
            if (result == null) {
                result = QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS).orderNo(orderNo)
                        .applyNo(!Strings.isNullOrEmpty(applyNo) ? applyNo : lendTransBo.getLendProcess().getCreditResult().getApplyNo())
                        .build();
            } else if (Strings.isNullOrEmpty(result.getApplyNo())) {
                result.setApplyNo(!Strings.isNullOrEmpty(applyNo) ? applyNo : lendTransBo.getLendProcess().getCreditResult().getApplyNo());
            }
            lendTransBo.getLendProcess().setLendResult(result);
            // 默认使用订单号作为担保号
            lendTransBo.getLendProcess().setInsurancePolicyNm(orderNo);
            if (!Strings.isNullOrEmpty(result.getLoanNo())) {
                lendTransBo.getLendProcess().setLoanNo(result.getLoanNo());
            }
            //增加一个标识，对于分期乐用于区分哪个process调用了资方订单查询接口
            if(lendTransBo.getDataJson() == null){
                JSONObject dataJson = new JSONObject();
                dataJson.put("LendQuotaProcess", true);
                lendTransBo.setDataJson(dataJson);
            } else {
                lendTransBo.getDataJson().put("LendQuotaProcess", true);
            }

            // 始终去查询结果
            processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的放款订单%s额度支用异常，入参异常", uid, orderNo), ex);
            result = QuotaHandleResult.builder()
                    .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s额度支用异常，状态未明", uid, orderNo), e);
            result = QuotaHandleResult.builder()
                    .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        }
        processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
