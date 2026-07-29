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
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

/**
 * 授信异步返回结果处理process
 **/
@Slf4j
@Component
public class PortraitQueryProcess extends AutoNameProcess<LendTransBo> {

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

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private RedisSerivce redisSerivce;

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
        LprApplyResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CREDIT_PORTRAIT_NOTIFY, lendForm.getBizSerial(), LprApplyResult.class);
        String bankSupport = lendForm.getBank();
        String uid = lendForm.getUid();
        PreCreditService creditApplyService = preCreditServiceFactory.getService(bankSupport);
        try {
            String queryApplyNo = null;
            if (StringUtils.isNotBlank(lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO))) {
                queryApplyNo = lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO);
            }
            // 查询授信结果
            CreditApplyInfoBo creditApplyInfoBo = CreditApplyInfoBo.builder()
                    .bank(lendTransBo.getBank())
                    .applyNo(queryApplyNo)
                    .dataJson(JSONObject.parseObject(JSON.toJSONString(lendTransBo.getLendProcess().getPortraitResult())))
                    .build();
            if (result == null) {

                if (StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                    return createPausedProcessResult("Please wait a moment and lend check again");
                }

                result = creditApplyService.queryLpr(creditApplyInfoBo);
            }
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
            }
            // 处理返回结果，及分支选择fact
            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                result.setCreditDate(new Date());
                result.setCreditEndDt(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(lendForm.getBank()).intValue()));
                if (lendTransBo.getLendProcess().getPortraitResult() != null) {
                    lendTransBo.getLendProcess().getPortraitResult().setStatus(result.getStatus());
                    lendTransBo.getLendProcess().getPortraitResult().setRetCode(result.getRetCode());
                    lendTransBo.getLendProcess().getPortraitResult().setRetMsg(Strings.isNullOrEmpty(result.getRetMsg()) ? "" : result.getRetMsg());
                }
                if (lendForm.getBank().equals(BankEnum.ZYBANK.name())) {
                    setCreditResultCaseZyBank(lendTransBo, result);
                }
                updateCreditPortrait(lendTransBo);
                doAfterPortraitQuery(context, lendTransBo.getBank());
                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, result.getStatus());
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

    /**
     * 中原银行特殊处理，设置授信结果
     *
     * @param lendTransBo
     * @param result
     */
    private void setCreditResultCaseZyBank(LendTransBo lendTransBo, LprApplyResult result) {
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();

        if (Objects.isNull(creditResult)) {
            creditResult = new CreditApplyResult();
        }

        creditResult.setStatus(result.getStatus());
        creditResult.setRetMsg(Strings.isNullOrEmpty(result.getRetMsg()) ? "" : result.getRetMsg());
        creditResult.setReason(Strings.isNullOrEmpty(result.getRetMsg()) ? "" : result.getRetMsg());
        lendTransBo.getLendProcess().setCreditResult(creditResult);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    public void updateCreditPortrait(LendTransBo lendTransBo) {

        creditPortraitService.updatePortrait(lendTransBo);
    }

    /**
     * 查询人行征信后的处理逻辑
     * hrbbcf使用该方法创建业务流，上传身份证正反面和征信查询授权书
     */
    private void doAfterPortraitQuery(ProcessContext<LendTransBo> context, String bank) {
        operatorDataBaseFactory.findConcreteService(bank).doAfterPortraitQuery(context);

    }
}
