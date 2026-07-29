package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.sync.plan.SyncPlanToLocalFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 富民扩展处理类
 */
@Slf4j
@Service
public class FmBankOperatorDataBaseService extends OperatorDataBaseAdapter {
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CommonUserRegisterService commonUserRegisterService;
    @Autowired
    private FmBankOperatorDataBaseService fmBankOperatorDataBaseService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CzBankOperatorDataBaseService czBankOperatorDataBaseService;
    @Autowired
    private SyncPlanToLocalFactory syncPlanToLocalFactory;
    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:repay:sync:%s";

    private static List<String> COMPONENT_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
            ComponentsEnum.FEE.name(),
            ComponentsEnum.INTEREST.name(),
            ComponentsEnum.AMOUNT.name());

    /**
     * 绑卡前，检查是否需要注册
     *
     * @param context
     */
    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ValidationLog validationLog = validationLogService.querySuccessCardInfo(bindCardBo.getTryBindCardReq().getUid(), bindCardBo.getTryBindCardReq().getCardNo());
        if (validationLog == null) {
            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
        } else {
            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.FALSE);
        }

        if (validationLog == null || validationLog.getThirdPartyChannel() == null) {
            UserRegisterResult userRegisterResult = commonUserRegisterService.userRegister(buildLendTransBo(bindCardBo.getTryBindCardReq()));
            if (userRegisterResult == null || !StatusEnum.SUCCESS.equals(userRegisterResult.getStatus())) {
                log.info("{}用户注册失败！", bindCardBo.getTryBindCardReq().getUid());
                throw new CjjClientException(ErrorResponse.RESPONSE_BLANK_CODE, "用户注册失败！");
            }
            fmBankOperatorDataBaseService.updateCustomerInfo(userRegisterResult.getUserId(), bindCardBo.getTryBindCardReq());
        }
    }

    /**
     * 绑卡成功后，将最新绑定的卡设置为默认卡
     *
     * @param context
     */
    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());

        // 如果绑卡成功，清除老的默认卡，设置当期卡为默认卡
        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            czBankOperatorDataBaseService.updateCardOriginalStatus(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        }
    }


    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        CreditContractInfo creditContractInfo=lendTransBo.getCreditContractInfo();
        LendForm lendForm = lendTransBo.getLendForm();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        LendProcessParam lendProcessParam=lendTransBo.getLendProcess();
        CreditApplyResult creditApplyResult=lendProcessParam.getCreditResult();
        //富民改造授信成功后再插入validationLog 数据
        ValidationLog validationLog=new ValidationLog();
        validationLog.setCardType(CardType.DEBIT.toString());
        //用户uid
        validationLog.setUid(lendTransBo.getUid());
        if(creditContractInfo!=null) {
            //用户名
            validationLog.setName(creditContractInfo.getCardVo().getUname());
            //用户身份号
            validationLog.setCertificateNo(creditContractInfo.getIdNo());
            //开户行
            validationLog.setBankName(creditContractInfo.getCardVo().getBankName());
            //卡号
            validationLog.setCardNo(creditContractInfo.getCardNo());
            //银行卡手机号
            validationLog.setMobile(creditContractInfo.getPhoneNo());
        }
        //资方返回的uid
        validationLog.setThirdPartyChannel(creditApplyResult.getCreditNo());
        //资方
        validationLog.setFund(lendTransBo.getBank());
        validationLog.setStatus(StatusEnum.SUCCESS.name());
        validationLogService.insertSelective(validationLog);
        if (validationLog != null) {
            JSONObject data = new JSONObject();
            data.put("userId", validationLog.getThirdPartyChannel());
            if (lendTransBo.getDataJson() == null) {
                lendTransBo.setDataJson(data);
            } else {
                lendTransBo.getDataJson().putAll(data);
            }
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, lendTransBo.getUid());
        dataJson.put(GwParamKeyConstant.DATA_JSON, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        CreditAccountResult resp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
        if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
            creditInfoWithBLOBs.setCreditAvailableLimit(resp.getCreditAvailableAmount());
            creditInfoWithBLOBs.setCreditLimit(resp.getCreditLimitAmount());
            creditInfoWithBLOBs.setId(creditInfo.getId());
            creditInfoWithBLOBs.setRsv2(resp.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(lendForm.getBank()) != null ?
                    DateUtils.dateToString(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(lendForm.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                    : null :
                    DateUtils.dateToString(resp.getCreditEndDt(), DateStyle.YYYY_MM_DD));
            creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
        }
    }

    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        log.info("富民同步还款计划请求参数repayTransBo：{}", JSONObject.toJSONString(repayTransBo));
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) && StatusEnum.SUCCESS == repayTransBo.getRepayResult().getStatus()) {
            try {
                // 设置入账明细
                setIncomeDetail(repayTransBo, transLog);
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("repayType", "ANY_REPAY");
                repayTransBo.getDataJson().putAll(jsonObject);
                //灵活还款同步还款计划
                RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                        .uid(repayTransBo.getUid())
                        .orderNo(repayTransBo.getOrderNo())
                        .bank(repayTransBo.getBank())
                        .dataJson(repayTransBo.getDataJson())
                        .lendForm(LendForm.builder().stageOrderNo(repayTransBo.getOrderNo()).build())
                        .build();

                IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(repayTransBo.getBank());
                RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
                if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                    String syncKey = String.format(PLAN_SYNC_PREFIX, repayTransBo.getOrderNo());
                    boolean isLocked = distributedLock.tryLock(syncKey);
                    if (isLocked) {
                        try {
                            //更新还款计划
                            List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                            if (!CollectionUtils.isEmpty(plans)) {
                                plans.sort(Comparator.comparing(repayPlan -> repayPlan.getStageNo()));
                                syncPlanToLocalFactory.sysStagePlan(plans, repayTransBo);
                                // 二清还款计划 还款成功更新应还
                                try {
                                    clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
                                } catch (Exception e) {
                                    log.warn("还款成功,二清数据处理异常,请求参数:{}, {}", repayTransBo.getBank(), JSONObject.toJSONString(repayTransBo));
                                }
                                return;
                            }
                        } finally {
                            distributedLock.unlock(syncKey);
                        }
                    }
                }
                throw CommonExceptionFactory.syncRepayPlanException;
            } catch (Exception e) {
                log.warn("富民同步还款计划失败，等待重试", e);
                throw CommonExceptionFactory.syncRepayPlanException;
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCustomerInfo(String bankUid, TryBindCardReq tryBindCardReq) {
        ValidationLog validationLog = new ValidationLog();
        validationLog.setBankName(tryBindCardReq.getOpenBank());
        validationLog.setCardNo(tryBindCardReq.getCardNo());
        validationLog.setCardType(CardType.DEBIT.toString());
        validationLog.setUid(tryBindCardReq.getUid());
        validationLog.setMobile(tryBindCardReq.getUserMobile());
        validationLog.setName(tryBindCardReq.getUserName());
        validationLog.setCertificateNo(tryBindCardReq.getIdNumber());
        validationLog.setThirdPartyChannel(bankUid);
        validationLog.setFund(tryBindCardReq.getBank());
        validationLog.setStatus(StatusEnum.PROCESS.name());
        validationLogService.insertSelective(validationLog);
    }

    private LendTransBo buildLendTransBo(TryBindCardReq tryBindCardReq) {
        LendForm lendForm = new LendForm();
        lendForm.setBank(tryBindCardReq.getBank());
        lendForm.setUid(tryBindCardReq.getUid());

        return LendTransBo.builder().lendForm(lendForm)
                .dataJson(new JSONObject())
                .lendProcess(LendProcessParam.builder().registerNo(UUID.randomUUID().toString()).build())
                .build();
    }

    private LendTransBo buildLendTransBo(ConfirmBindCardReq confirmBindCardReq, String bankUid) {
        LendForm lendForm = new LendForm();
        lendForm.setBank(confirmBindCardReq.getBank());
        lendForm.setUid(confirmBindCardReq.getUid());

        return LendTransBo.builder().lendForm(lendForm)
                .dataJson(new JSONObject())
                .lendProcess(LendProcessParam.builder().registerNo(bankUid).build())
                .build();
    }

    /**
     * 设置入账明细
     */
    private void setIncomeDetail(RepayTransBo repayTransBo, TransLog transLog) {
        RepayResult repayResult = repayTransBo.getRepayResult();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        if (stageOrder != null) {
            transLog.setAssetId(stageOrder.getAssetId());
        }
        if (repayResult.getRepayExts() == null) {
            return;
        }

        Map<String, String> exts = repayResult.getRepayExts();
        List<PreRepayResp.AmountDetail> components = Lists.newArrayList();

        // 设置最小期实还成份
        Integer minStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
        COMPONENT_LIST.forEach(component -> {
            components.add(buildAmountDetail(minStage, component, exts));
        });

        // 未来期实还
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());

        stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo() > minStage).forEach(stagePlan -> {
            COMPONENT_LIST.forEach(component -> {
                components.add(buildAmountDetail(stagePlan.getStageNo(), component, null));
            });
        });

        repayResult.setAmountDetails(components);
        transLog.setRespInfo(JSON.toJSONString(repayResult));
    }

    private PreRepayResp.AmountDetail buildAmountDetail(Integer stage, String repayBalanceType, Map<String, String> repayExt) {
        Integer amount = Optional.ofNullable(repayExt).map(ext -> new BigDecimal(ext.getOrDefault(repayBalanceType, "0")).intValue()).orElse(0);
        return PreRepayResp.AmountDetail.builder()
                .stage(stage)
                .repayBalanceType(repayBalanceType)
                .amount(amount)
                .build();
    }


    @Override
    public String getBank() {
        return BankEnum.FMBANK.name();
    }
}
