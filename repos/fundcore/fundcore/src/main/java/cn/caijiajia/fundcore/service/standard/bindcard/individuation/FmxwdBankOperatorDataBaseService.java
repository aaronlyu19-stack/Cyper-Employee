package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class FmxwdBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private FmBankOperatorDataBaseService fmBankOperatorDataBaseService;
    @Autowired
    private CzBankOperatorDataBaseService czBankOperatorDataBaseService;

    /**
     * 绑卡前，检查是否需要注册
     *
     * @param context
     */
    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        fmBankOperatorDataBaseService.doBeforeTryBindCard(context);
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
        fmBankOperatorDataBaseService.doAfterCreditSuccess(context);
    }

    @Override
    public String getBank() {
        return BankEnum.FMXWDBANK.name();
    }
}
