package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_APPLY_STATUS;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.NEED_CREDIT_APPLY;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.DENIED;

/**
 * Created by huangshimin on 2019-10-19.
 */
@Slf4j
@Component
public class OnceCreditCheckProcess extends AutoNameProcess<LendTransBo> {

    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList(CreditStatusEnum.CREATED.name(), CreditStatusEnum.PROCESSING.name());

    /**
     * 授信成功的状态
     */
    private static final List<String> CREDIT_SUCCESS_STATUS = Lists.newArrayList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.AUTHORIZED.name());

    private static final String ONCE_CREDIT_CHECK = "fundcore:once:credit:check:%s";


    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String bank = lendForm.getBank();
        String uid = lendForm.getUid();

        CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
        //授信的时候需要联合建模的一些参数
        if (null != creditPortrait && !StatusEnum.FAIL.name().equals(creditPortrait.getStatus())) {
            if (StatusEnum.SUCCESS.name().equals(creditPortrait.getStatus())) {
                lendTransBo.getDataJson().put("riskCheckNo", creditPortrait.getApplyNo());
            } else {
                return createPausedProcessResult("风控核查未返回结果");
            }
        }

        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            //设置协议传输节点，衔接标准协议流程
            context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
            context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }

        String checkKey = String.format(ONCE_CREDIT_CHECK, lendForm.getUid());
        boolean isLocked = distributedLock.tryLock(checkKey);
        if (isLocked) {

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

            try {
                if (null == creditInfo) {
                    //没有授信记录，插入授信记录，直接走授信流程，设置输入项走授信
                    creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm));
                    lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
                    if (StringUtils.isBlank(lendTransBo.getLendProcess().getCreditApplyNo())) {
                        String seqNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.CREDIT);
                        lendTransBo.getLendProcess().setCreditApplyNo(seqNo);
                    }
                    context.addFact(NEED_CREDIT_APPLY, YesNoEnum.YES);
                    return createSuccessProcessResult();
                }

                String creditStatus = creditInfo.getCreditStatus();
                //判断是否有卡在授信环节的记录，有的话就暂停等待
                if (CREDIT_PROCESSING_STATUS.contains(creditStatus)) {
                    return createPausedProcessResult("have a credit data in processing,Please wait a moment");
                }

                if (DENIED.name().equals(creditStatus)) {
                    if (creditInfoService.checkFundForBidden(bank, creditInfo) && afreshCredit(lendTransBo, lendForm, context, creditInfo)) {
                        return createSuccessProcessResult();
                    }
                    // 第一次授信失败，再次授信也是失败，直接放款失败
                    buildLendFailedResult(lendForm, lendTransBo);
                    context.addFact(FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);

                }

                //授信成功的，判断有效期
                if (CREDIT_SUCCESS_STATUS.contains(creditStatus)) {

                    Map<String, Integer> singleCreditEffectiveDay = configs.getSingleCreditEffectiveDay();
                    Integer effectiveDay = singleCreditEffectiveDay.get(bank);
                    //授信结束时间
                    Date creditEndDate = StringUtils.isBlank(creditInfo.getRsv2()) ? new DateTime(creditInfo.getCreatedAt()).plusDays(effectiveDay).toDate()
                            : DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);

                    if (singleCreditValid(creditEndDate, bank)) {
                        //在授信有效期内
                        lendTransBo.setBizSupport(BizSupportEnum.LEND);
                        String seqNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.LEND);
                        lendTransBo.getLendProcess().setApplyNo(seqNo);
                        context.addFact(NEED_CREDIT_APPLY, YesNoEnum.NO);
                    } else {
                        //授信时间过了，重新走授信
                        if (!afreshCredit(lendTransBo, lendForm, context, creditInfo)) {
                            return createPausedProcessResult(String.format("用户%s的授信记录入库失败", lendForm.getUid()));
                        }
                    }
                }
            } finally {
                distributedLock.unlock(checkKey);
            }
        } else {
            return createPausedProcessResult(String.format("%s未获取到资源", lendForm.getStageOrderNo()));
        }


        return createSuccessProcessResult();
    }

    public boolean afreshCredit(LendTransBo lendTransBo, LendForm lendForm, ProcessContext<LendTransBo> context, CreditInfo creditInfo) {
        boolean updateFlag = false;
        if (creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm)) == 1) {
            String seqNo = sequenceUtil.getSeqNo(lendForm.getBank(), BizSupportEnum.CREDIT);
            lendTransBo.getLendProcess().setCreditApplyNo(seqNo);
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
            context.addFact(NEED_CREDIT_APPLY, YesNoEnum.YES);
            updateFlag = true;
        }
        return updateFlag;
    }

    /**
     * 单次授信时间有效
     *
     * @param creditEndDate 授信结束时间
     * @return true 授信有效期内
     */
    public boolean singleCreditValid(Date creditEndDate, String bank) {
        DateTime creditEndTime = new DateTime(creditEndDate);

        return creditEndTime.isAfterNow();
    }


    private void buildLendFailedResult(LendForm lendForm, LendTransBo lendTransBo) {
        lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("用户已在该资方授信失败，不允许再次授信")
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount())
                .build());
    }

    private ApplyCreditInfo buildApplyCreditInfoReq(LendForm lendFrom) {
        Map<String, Object> params = new HashMap<>(1);
        if (Objects.equals(lendFrom.getFundLendMode(), CutLineModelEnum.CUT_LINE_MODE.name())) {
            params.put(CutLineConstant.CUT_LINE_MODE, lendFrom.getFundLendMode());
        }
        return ApplyCreditInfo.builder()
                .uid(lendFrom.getUid())
                .bank(lendFrom.getBank())
                .assetId(lendFrom.getBank())
                .bizSerial(lendFrom.getBizSerial())
                .isApplyCredit(true)
                .params(params)
                .shareGroup(standardGrayChecker.queryShareGroup(lendFrom.getBank(), lendFrom.getAssetId()))
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
