package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONPath;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.NEED_CREDIT_APPLY;

/**
 * 授信入口
 *
 * @Author wangjingyuan
 * @Date 2019-04-16 10:23
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class CreditEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Autowired
    private Configs configs;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());
    }
    /**
     * 授信申请入库
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            //  以下两个输入项，组成一个授信前
            context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
            context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }
        lendTransBo.setCurStage(BizStageEnum.CREDIT);
        context.addFact("bank", lendTransBo.getBank());
        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (!CollectionUtils.isEmpty(onceCreditApply)
                && onceCreditApply.contains(lendForm.getBank())) {
            // 非笔笔授信
            return onceCreditApply(context, lendTransBo);
        }

        // 笔笔授信
        try {
            creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm));
            context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn(String.format("用户%s的授信记录入库失败", lendForm.getUid()), e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    private ApplyCreditInfo buildApplyCreditInfoReq(LendForm lendFrom) {
        Map<String, Object> params = new HashMap<>();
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

    /**
     * 非笔笔授信
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    private ProcessResult onceCreditApply(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        try {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            if (creditInfo != null) {
                String creditStatus = creditInfo.getCreditStatus();
                // 处理中状态
                if (CREDIT_PROCESSING_STATUS.contains(creditStatus)) {
                    log.warn("uid={}存在非终态授信记录,status={}", lendForm.getUid(), creditStatus);
                    return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED)
                            .message(String.format("uid=%s存在非终态授信记录,status=%s", lendForm.getUid(), creditStatus))
                            .build();
                    // 授信成功 或 授权
                } else if (CreditStatusEnum.SUCCESS.name().equals(creditStatus) || CreditStatusEnum.AUTHORIZED.name().equals(creditStatus)) {
                    // 判断是否已失效
                    if (!Strings.isNullOrEmpty(creditInfo.getRsv2())) {
                        Date creditEndDt = DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
                        // 授信失效日期早于当前日期，则需要重新授信(百信在授信截止日当天依然是有效状态)
                        if (BankEnum.AIBANK.toString().equals(lendForm.getBank()) ? DateUtils.compareDate(creditEndDt,new Date()) < 0 : creditEndDt.before(new Date())) {
                            // 尝试插入或更新授信申请
                            if (creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm)) == 1) {
                                context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
                                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();

                            } else {
                                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message(String.format("用户%s的授信记录入库失败", lendForm.getUid())).build();
                            }
                        }

                    }

                    //亿联授信1个自然年之后需要重新授信
                    if (BankEnum.YILLION.toString().equals(lendForm.getBank()) || BankEnum.YLYXBANK.name().equals((lendForm.getBank()))){
                        if (creditInfo.getCreditAt() == null || DateUtils.compareDate(DateUtils.addYear(creditInfo.getCreditAt(),1),new Date()) < 0){
                            if (creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm)) == 1) {
                                context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
                                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                            } else {
                                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message(String.format("用户%s的授信记录入库失败", lendForm.getUid())).build();
                            }
                        }
                    }

                    CreditApplyResult result = CreditApplyResult.builder()
                            .uid(lendForm.getUid())
                            .bank(lendForm.getBank())
                            .status(StatusEnum.SUCCESS)
                            .build();

                    String responseInfo = creditInfo.getResponseInfo();
                    if (StringUtils.isNotBlank(responseInfo)) {
                        String creditContractNo = (String) JSONPath.read(responseInfo, "$.creditContractNo");
                        result.setCreditContractNo(creditContractNo);
                    }


                    // 并发场景下，更新授信申请号为授信成功那笔订单的
                    lendTransBo.getLendProcess().setCreditApplyNo(creditInfo.getCreditNo());

                    lendTransBo.getLendProcess().setCreditResult(result);
                    context.addFact(NEED_CREDIT_APPLY, "ALREADY_CREDIT");
                    // 走放款流程
                    context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.SUCCESS);
                } else {
                    // 授信失败 或 拒绝 或 过期
                    CreditApplyResult result = CreditApplyResult.builder()
                            .uid(lendForm.getUid())
                            .bank(lendForm.getBank())
                            .status(StatusEnum.FAIL)
                            .retCode(String.valueOf(ErrorResponse.CREDIT_DENIED_CODE))
                            .retMsg(ErrorResponse.CREDIT_DENIED_MSG)
                            .build();
                    lendTransBo.getLendProcess().setCreditResult(result);

                    context.addFact(NEED_CREDIT_APPLY, "FAIL");
                    // 走授信失败流程
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                    // 走放款失败流程
                    context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                }
            } else {
                creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm));
                context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
            }

            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();

        } catch (Exception e) {
            log.warn(String.format("用户%s的授信记录入库失败", lendForm.getUid()), e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message(String.format("用户%s的授信记录入库失败", lendForm.getUid())).build();
        }
    }
}
