package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 中原分润4期扩展处理类
 */
@Service
public class ZyxfBankV4OperatorDataBaseService extends OperatorDataBaseAdapter {

    private static final String SUCCESS_CODE = "S";
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CzBankOperatorDataBaseService czBankOperatorDataBaseService;

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);

    }
    /**
     * 绑卡成功后,检查是否通知变更卡信息
     *
     * @param context
     */
    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(confirmBindCardReq.getUid());
        if (CollectionUtils.isEmpty(validationLogs)) {
            return;
        }

        ValidationLog vLog = validationLogs.stream().filter(validationLog -> validationLog.getCardNo().equals(confirmBindCardReq.getCardNo())).findFirst().orElse(null);
        if (vLog == null) {
            return;
        }

        validationLogs.stream().filter(validationLog -> !validationLog.getCardNo().equals(confirmBindCardReq.getCardNo()) && SUCCESS_CODE.equals(vLog.getThirdPartyResult())).findFirst()
                .ifPresent(vlog -> context.addFact(DecisionInputConstant.FACT_CHECK_NEED_CHANGE_CARD, StatusEnum.SUCCESS)
                );

        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            ValidationLogExample example = new ValidationLogExample();
            example.createCriteria().andIdEqualTo(vLog.getId());
            ValidationLog validationLog = new ValidationLog();
            validationLog.setThirdPartyResult(SUCCESS_CODE);
            validationLogService.updateValidationByExample(validationLog, example);
        }
    }

    /**
     * 换绑卡成功后，将最新绑定的卡设置为默认卡
     *
     * @param context
     */
    @Override
    public void doAfterChangeCardSuccess(ProcessContext context, ConfirmBindCardResult result) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());

        // 如果绑卡成功，清除老的默认卡，设置当期卡为默认卡
        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            czBankOperatorDataBaseService.updateCardOriginalStatus(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        }
    }

    @Override
    public String getBank() {
        return BankEnum.ZYXFBANKV4.name();
    }
}
