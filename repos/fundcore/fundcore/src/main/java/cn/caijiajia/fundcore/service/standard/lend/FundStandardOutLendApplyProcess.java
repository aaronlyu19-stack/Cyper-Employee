package cn.caijiajia.fundcore.service.standard.lend;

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
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.applyprop.IpGpsService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.QuotaHandleServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.CommonConstant.LEND_NEED_UPLOAD_PIC_IO;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.LEND_REDIS_SUFFIX;

/**
 * 放款申请
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:10
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_APPLY)
public class FundStandardOutLendApplyProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {


    @Autowired
    private StageService stageService;

    @Autowired
    private QuotaHandleServiceFactory quotaHandleServiceFactory;

    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RedisSerivce redisService;

    @Autowired
    private Configs configs;

    @Autowired
    private UploadDataService uploadDataService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private IpGpsService ipGpsService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, lendTransBo);
        fundTransFlowContext.setBizNo(lendTransBo.getLendProcess().getApplyNo());
        return fundTransFlowContext;
    }

    /**
     * 额度支用（放款申请）
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 防重复请求: Redis缓存判断是否已经执行过放款请求(缓存7天)
        String redisKey = String.join("_", lendTransBo.getBizSerial(), LEND_REDIS_SUFFIX);
        if (redisService.setIfAbsent(redisKey, String.valueOf(System.currentTimeMillis()), 7, TimeUnit.DAYS)) {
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

        // 针对资方生成申请号，直接拿授信返回结果中的
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        QuotaHandleResult result;
        String applyNo = lendTransBo.getLendProcess().getApplyNo();

        //重转轻场景需要协议号共享
        if (BankEnum.ORANGEFUNDJJFF.name().equals(lendTransBo.getBank())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
            Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(order.getLendCardNo());
            lendTransBo.setCreditContractInfo(contractNo.get("ALLINPAY"));
        }

        // 文件流, 如果配置了对应的银行编码，则把身份证OCR、活体图片塞到申请字段里直接传给资方
        UploadFaceImageInfoBo uploadFaceImageInfoBo = null;
        if (configs.getBankAssetidList().containsKey(LEND_NEED_UPLOAD_PIC_IO)
                && configs.getBankAssetidList().get(LEND_NEED_UPLOAD_PIC_IO).contains(bankSupport)) {
            uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                    .bank(lendForm.getBank())
                    .idCard(lendTransBo.getLendProcess().getIdCard())
                    .name(lendTransBo.getLendProcess().getCustName())
                    .build();
            uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);
        }


        try {

            String pausedKey = redisService.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.LEND_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            //漂ipGps
            ipGpsService.resetIpOrGpsFromFacts(lendTransBo, processContext.getFacts());

            stageService.saveTransSerialByBizSerial(lendForm.getBizSerial(), applyNo);

            IQuotaHandleService quotaHandleService = quotaHandleServiceFactory.getService(bankSupport);
            Date lendApplyTime = new Date();
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(applyNo)
                    .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount()).uid(uid).bank(bankSupport).dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .transferReq(lendTransBo.getTransferSeq())
                    .creditContractInfo(lendTransBo.getCreditContractInfo())
                    .uploadFaceImageInfoBo(uploadFaceImageInfoBo)
                    .applyDt(lendApplyTime)
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .loanTrialNo(lendTransBo.getLendProcess() == null ? null : lendTransBo.getLendProcess().getLoanTrialNo())
                    .build();
            lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
            if (creditResult != null) {
                quotaHandleInfoBo.setCreditNo(creditResult.getCreditNo());
            }

            // 额度支用
            result = quotaHandleService.handleQuota(lendForm, quotaHandleInfoBo);


            // 支用结果为null时，默认为处理中
            if (result == null) {
                result = QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS).orderNo(orderNo)
                        .applyNo(!Strings.isNullOrEmpty(applyNo) ? applyNo : lendTransBo.getLendProcess().getCreditResult().getApplyNo())
                        .build();
            } else if (Strings.isNullOrEmpty(result.getApplyNo())) {
                result.setApplyNo(!Strings.isNullOrEmpty(applyNo) ? applyNo : lendTransBo.getLendProcess().getCreditResult().getApplyNo());
            }

            lendTransBo.getLendProcess().setLendResult(result);
            if (!Strings.isNullOrEmpty(result.getLoanNo())) {
                lendTransBo.getLendProcess().setLoanNo(result.getLoanNo());
                //xyxj loanReciptNo 卡单时候没有将该字段落到业务库 的 stage_order 这个地方,如果资方返回了借据号,进行落库更新
                //不过 xyxj 放款申请的时候返回的loanNo和放款查询时不一致,相当于放款查询时候的contractNo,要存到fund_account_no中
                //卡单查询的时候,将xyxj的数据做一下转换进行展示
                if (BankEnum.XYXJ.name().equals(bankSupport)) {
                    stageOrderService.updateFundAccountNo(orderNo, lendForm.getBizSerial(), result.getLoanNo());
                }
            }
            if (!Strings.isNullOrEmpty(result.getRetCode())) {
                processContext.addFact(DecisionInputConstant.FACT_CHECK_FUND_STANDARD_LEND_APPLY_RESULT_CODE, result.getRetCode());
            }
        } catch (CjjClientException ex) {
            log.warn("用户放款申请异常,uid={},orderNo={}", uid, orderNo, ex);
            result = QuotaHandleResult.builder()
                    .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        } catch (Exception e) {
            log.warn("用户放款申请异常，状态未明,uid={},orderNo={}", uid, orderNo, e);
            result = QuotaHandleResult.builder()
                    .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        }
        // 输入项调用查询，如果有缓存，清除缓存
        creditInfoService.deleteCreditAccountStatusCache(uid, lendTransBo.getBank(), lendTransBo.getAssetId());
        // 始终去查询结果
        processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
