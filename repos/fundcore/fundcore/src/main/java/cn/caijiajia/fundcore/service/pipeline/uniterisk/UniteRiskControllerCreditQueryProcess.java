package cn.caijiajia.fundcore.service.pipeline.uniterisk;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.riskcontrol.ICreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.riskcontrol.UniteRiskControlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Component
public class UniteRiskControllerCreditQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private UniteRiskControlService uniteRiskControlService;

    @Autowired
    private Configs configs;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CommonService commonService;
    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            if (StatusEnum.FAIL == context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT) ||
                    StatusEnum.SUCCESS == context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT)) {
                creditPortraitService.updatePortrait(context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT).toString(), lendTransBo, null);
                return createSuccessProcessResult();
            }
            LendForm lendForm = lendTransBo.getLendForm();
            String bank = lendTransBo.getBank();

            CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(lendTransBo.getLendForm().getUid());
            // 申请号
            String seqNo;
            if (StringUtils.isBlank(creditPortrait.getApplyNo())) {
                seqNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.UNITE_RISK_CONTROL);

                CreditPortraitWithBLOBs record = new CreditPortraitWithBLOBs();
                record.setApplyNo(seqNo);
                creditPortraitService.updateSelectPortrait(lendTransBo.getLendForm().getUid(), record);
            } else {
                seqNo = creditPortrait.getApplyNo();
            }
            JSONObject dataJson = lendTransBo.getDataJson();
            if (dataJson == null) {
                dataJson = new JSONObject();
                dataJson.put("applyNo", seqNo);
            } else {
                dataJson.put("applyNo", seqNo);
            }
            lendTransBo.setDataJson(dataJson);

            String redisKey = String.format(FgCallbackByRedisAndFlowHandler.REDIS_KEY, bank, BizSupportEnum.UNITE_RISK_CONTROL.name(), lendForm.getBizSerial());
            String registerResultStr = redisClient.getRedisOps().opsForValue().get(redisKey);
            UserRegisterResult result;
            // 优先从缓存中取，没有再走查询
            if (!Strings.isNullOrEmpty(registerResultStr)) {
                result = JSONObject.parseObject(registerResultStr, UserRegisterResult.class);
            } else {
                //根据资方选择放款查询时间，没有配置的，取默认时间
                boolean flag = Optional.ofNullable(configs.getQueryWaitTimeConf().get(BizSupportEnum.UNITE_RISK_CONTROL.name())).isPresent();
                Integer timeWait = 1;
                if (flag && Optional.ofNullable(configs.getQueryWaitTimeConf().get(BizSupportEnum.UNITE_RISK_CONTROL.name()).get(lendForm.getBank())).isPresent()){
                    timeWait = Optional.ofNullable(configs.getQueryWaitTimeConf().get(BizSupportEnum.UNITE_RISK_CONTROL.name()).get(lendForm.getBank())).get();
                }else if(flag && Optional.ofNullable(configs.getQueryWaitTimeConf().get(BizSupportEnum.UNITE_RISK_CONTROL.name()).get("DEFAULT")).isPresent()){
                    timeWait = Optional.ofNullable(configs.getQueryWaitTimeConf().get(BizSupportEnum.UNITE_RISK_CONTROL.name()).get("DEFAULT")).orElse(1);
                }

                //暂停一会去查
                if (!bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), timeWait)) {
                    return createPausedProcessResult("Please wait a moment and query again");
                }

                //获取token，不用token的直接跳过
                if (configs.getGetBankTokenInfo().containsKey(bank)) {
                    String accessToken = commonService.getAccessToken(bank);
                    if (StringUtils.isNotBlank(accessToken)) {
                        lendTransBo.setAccessToken(accessToken);
                    } else {
                        return createPausedProcessResult("Token not obtained");
                    }
                }
                ICreditPortraitService service = uniteRiskControlService.findCreditPoraitService(BankEnum.valueOf(lendTransBo.getBank()));
                result = service.userCreditPortraitQuery(lendTransBo);
            }

            return Optional.ofNullable(result).map(registerResult -> handleResult(result, context, lendTransBo))
                    .orElseGet(() -> createPausedProcessResult("联合风控fundgw返回为null"));
        } catch (Exception e) {
            log.warn("联合风控查询异常，lendTransBo={}", JSONObject.toJSONString(lendTransBo), e);
        }
        return createPausedProcessResult("未查询到联合风控结果");
    }

    private ProcessResult handleResult(UserRegisterResult result, ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        lendTransBo.getLendProcess().setUserRegisterResult(result);
        switch (result.getStatus()) {
            case SUCCESS:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
                creditPortraitService.updatePortrait(CreditPortraitStatusEnum.SUCCESS.toString(), lendTransBo, null);
                lendTransBo.getLendProcess().setCreditResult(buildCreditApplyResult(result, lendTransBo));
                return createSuccessProcessResult();
            case FAIL:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                creditPortraitService.updatePortrait(CreditPortraitStatusEnum.FAIL.toString(), lendTransBo, null);
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("联合风控失败"))
                        .build());
                lendTransBo.getLendProcess().setCreditResult(buildCreditApplyResult(result, lendTransBo));
                return createSuccessProcessResult();
            case NOT_EXIST:
                if (bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), null)) {
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                    creditPortraitService.updatePortrait(CreditPortraitStatusEnum.FAIL.toString(), lendTransBo, false);
                    lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                            .status(StatusEnum.FAIL)
                            .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("联合风控不存在"))
                            .build());
                    result.setStatus(StatusEnum.FAIL);
                    lendTransBo.getLendProcess().setCreditResult(buildCreditApplyResult(result, lendTransBo));
                    return createSuccessProcessResult();
                }
                return createPausedProcessResult(Optional.ofNullable(result.getRetMsg()).orElse("联合风控结果未明"));
            default:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.PROCESS);
                return createPausedProcessResult(Optional.ofNullable(result.getRetMsg()).orElse("联合风控结果未明"));
        }
    }

    private CreditApplyResult buildCreditApplyResult(UserRegisterResult result, LendTransBo lendTransBo) {
        JSONObject dataJson = lendTransBo.getDataJson();
        BigDecimal creditLimit = dataJson.getInteger("hbCreditLimit") != null && dataJson.getInteger("hbCreditLimit") != 0 ? new BigDecimal(dataJson.getInteger("hbCreditLimit")).multiply(new BigDecimal("1.8")) : new BigDecimal("5000000");
        return CreditApplyResult.builder()
                .applyNo(result.getRequestNo())
                .status(result.getStatus())
                .reason(result.getRetMsg())
                .creditEndDt(result.getCreditEndDt())
                .creditDate(result.getCreditDate())
                .limitAmt(Math.min(creditLimit.intValue(), 5000000))
                .uid(lendTransBo.getUid())
                .bank(lendTransBo.getBank())
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
