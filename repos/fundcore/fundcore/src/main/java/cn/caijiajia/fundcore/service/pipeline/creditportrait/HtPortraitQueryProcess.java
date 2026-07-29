package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;

/**
 * 授信异步返回结果处理process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:18
 * @Version 1.0
 **/
@Slf4j
@Component
public class HtPortraitQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private PreCreditServiceFactory preCreditServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private CreditPortraitService creditPortraitService;

    /**
     * 授信申请结果查询
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        if (commonService.isDarkness(lendForm.getBank())) {
            return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
        }

        //上海农商申请拒绝03
        if((lendForm.getBank().equals(BankEnum.SRCBANK.name())
                &&!lendTransBo.getBizSupport().equals(BizSupportEnum.LEND))) {
            if(StringUtils.isEmpty(lendTransBo.getLendProcess().getCreditResult().getRetCode())) {
                lendTransBo.getLendProcess().getCreditResult().setRetCode("03");
            }

            if(lendTransBo.getLendProcess().getCreditResult().getRetCode().equals("03")) {
                lendTransBo.getLendProcess().setPortraitResult(buildPortraitResult(lendTransBo));
                lendTransBo.getLendProcess().setCreditResult(buildCreditResult(lendTransBo));
                doAfterThings(lendTransBo);
                context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }
        }

        String bankSupport = lendForm.getBank();
        String uid = lendForm.getUid();
        PreCreditService creditApplyService = preCreditServiceFactory.getService(bankSupport);
        try {
            String queryApplyNo = null;
            if (StringUtils.isNotBlank(lendTransBo.getDataJson().getString(CREDIT_APPLY_NO))) {
                queryApplyNo = lendTransBo.getDataJson().getString(CREDIT_APPLY_NO);
            }
            // 查询授信结果
            CreditApplyInfoBo creditApplyInfoBo = CreditApplyInfoBo.builder()
                    .bank(lendTransBo.getBank())
                    .applyNo(queryApplyNo)
                    .build();

            LprApplyResult result = creditApplyService.queryLpr(creditApplyInfoBo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = LprApplyResult.builder()
                        .status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.PRE_CREDIT_QUERY.getBizName()))
                        .isFundRetMsg(true)
                        .build();
            }
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setPortraitResult(result);
            // 超出时间仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
                if (isOverTimeLimit) {
                    result.setStatus(StatusEnum.FAIL);
                }

                if((lendForm.getBank().equals(BankEnum.SRCBANK.name())
                        &&!lendTransBo.getBizSupport().equals(BizSupportEnum.LEND))) {
                    doAfterThings(lendTransBo);
                }
            }
            // 处理返回结果，及分支选择fact
            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                result.setCreditDate(new Date());
                result.setCreditEndDt(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(lendForm.getBank()).intValue()));
                if(lendTransBo.getLendProcess().getCreditResult()!=null){
                    lendTransBo.getLendProcess().getCreditResult().setStatus(result.getStatus());
                    lendTransBo.getLendProcess().getCreditResult().setRetMsg(Strings.isNullOrEmpty(result.getRetMsg()) ? "" : result.getRetMsg());
                    lendTransBo.getLendProcess().getCreditResult().setReason(Strings.isNullOrEmpty(result.getRetMsg()) ? "" : result.getRetMsg());
                }
                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, result.getStatus());
                //上海农商银行放款暂不走此流程
                if(!(lendForm.getBank().equals(BankEnum.SRCBANK.name())
                        &&lendTransBo.getBizSupport().equals(BizSupportEnum.LEND))) {
                    doAfterThings(lendTransBo);
                }
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            } else {
                log.info("查询用户{}在资方{}的授信结果未明，等待再次处理", uid, bankSupport);
                context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.PROCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
        } catch (Exception e) {
            log.warn("查询授信结果失败，等待再次查询", e);
            // 设置输入项，重试查询
            context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    private CreditApplyResult buildCreditResult(LendTransBo lendTransBo) {
        return CreditApplyResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(lendTransBo.getLendProcess().getCreditResult().getRetMsg())
                .retCode(lendTransBo.getLendProcess().getCreditResult().getRetCode())
                .reason(lendTransBo.getLendProcess().getCreditResult().getRetMsg())
                .build();
    }

    private LprApplyResult buildPortraitResult(LendTransBo lendTransBo) {
        JSONObject creditResult=new JSONObject();
        creditResult.put("status",lendTransBo.getLendProcess().getCreditResult().getRetCode());
        creditResult.put("msg",lendTransBo.getLendProcess().getCreditResult().getRetMsg());
        creditResult.put("pbcData","");
        return LprApplyResult.builder()
                .retMsg(lendTransBo.getLendProcess().getCreditResult().getRetMsg())
                .retCode(lendTransBo.getLendProcess().getCreditResult().getRetCode())
                .status(StatusEnum.FAIL)
                .bussSeqNo(lendTransBo.getDataJson().getString(CREDIT_APPLY_NO))
                .creditResult(creditResult.toJSONString())
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    public void doAfterThings(LendTransBo lendTransBo) {

        creditPortraitService.updatePortrait(lendTransBo);
    }
}
