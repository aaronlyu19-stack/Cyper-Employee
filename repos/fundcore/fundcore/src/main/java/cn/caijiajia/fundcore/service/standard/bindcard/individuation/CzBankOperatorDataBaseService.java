package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 稠州银行扩展处理类
 *
 * @author zengxiaojie
 */
@Service
public class CzBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private CzBankOperatorDataBaseService czBankOperatorDataBaseService;


    /**
     * 绑卡前，判断当前传入的卡号是否与绑卡表中最新的卡号一致，如果不一致，还需要调用资方绑卡接口
     *
     * @param context
     */
    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        List<ValidationLog> allSuccessCardByUid = validationLogService.getAllSuccessCardByUid(bindCardBo.getTryBindCardReq().getUid());
        if (CollectionUtils.isEmpty(allSuccessCardByUid)) {
            return;
        }
        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
        ValidationLog defaultCard = allSuccessCardByUid.stream()
                .filter(validationLog -> tryBindCardReq.getBank().equals(validationLog.getFund()))
                .filter(validationLog -> "DEFAULT".equals(validationLog.getStatusOriginal()))
                .findFirst()
                .orElse(null);

        // 如果已经存在默认卡卡号与当前传入卡号一致，则不需要绑卡
        if (bindCardBo != null && defaultCard != null && defaultCard.getCardNo().equals(tryBindCardReq.getCardNo())) {
            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.FALSE);
        } else {
            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
        }

    }

    /**
     * 绑卡成功后，将最新绑定的卡设置为默认卡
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

    @Transactional(rollbackFor = Exception.class)
    public void updateCardOriginalStatus(String uid, String cardNo) {
        validationLogService.clearDefaultCardOriginal(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }
    @Override
    public String getBank() {
        return BankEnum.CZBANK.name();
    }
}
