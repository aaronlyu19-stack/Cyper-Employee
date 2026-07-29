package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

/**
 * 富民扩展处理类
 */
@Slf4j
@Service
public class FmFrOperatorDataBaseService extends OperatorDataBaseAdapter {
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CommonUserRegisterService commonUserRegisterService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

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
            updateCustomerInfo(userRegisterResult.getUserId(), bindCardBo.getTryBindCardReq());
        }
    }

    private void updateCustomerInfo(String bankUid, TryBindCardReq tryBindCardReq) {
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
            updateCardOriginalStatus(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        }
    }

    public void updateCardOriginalStatus(String uid, String cardNo) {
        validationLogService.clearDefaultCardOriginal(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }


    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(lendForm.getUid(), lendForm.getDebitCardNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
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
            creditInfoWithBLOBs.setFundInterestRate(resp.getRate());
            creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-资方额度接口异常");
        }
    }

    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {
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


    @Override
    public String getBank() {
        return BankEnum.FMFR.name();
    }
}
