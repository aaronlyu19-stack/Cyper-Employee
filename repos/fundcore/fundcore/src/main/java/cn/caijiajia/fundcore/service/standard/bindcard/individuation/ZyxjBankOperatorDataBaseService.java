package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ZYXJBANK扩展处理类
 *
 * @author lv
 */
@Slf4j
@Service
public class ZyxjBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private ZyxjBankOperatorDataBaseService zyxjBankOperatorDataBaseService;
//    @Override
//    public void doBeforeTryBindCard(ProcessContext context) {
//        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
//        List<ValidationLog> allSuccessCardByUid = validationLogService.getAllSuccessCardByUid(bindCardBo.getTryBindCardReq().getUid());
//        if (CollectionUtils.isEmpty(allSuccessCardByUid)) {
//            return;
//        }
//        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
//        ValidationLog defaultCard = allSuccessCardByUid.stream()
//                .filter(validationLog -> tryBindCardReq.getBank().equals(validationLog.getFund()))
//                .filter(validationLog -> "DEFAULT".equals(validationLog.getStatusOriginal()))
//                .findFirst()
//                .orElse(null);
//
//        // 如果已经存在默认卡卡号与当前传入卡号一致，则不需要绑卡
//        if (bindCardBo != null && defaultCard != null && defaultCard.getCardNo().equals(tryBindCardReq.getCardNo())) {
//            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.FALSE);
//        } else {
//            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
//        }
//
//    }


    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);

    }

    /**
     * 绑卡成功后，判断是否需要换绑卡
     *
     * @param context
     */
    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(bindCardBo.getConfirmBindCardReq().getUid());
        if (CollectionUtils.isEmpty(validationLogs)) {
            return;
        }
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogs.stream().filter(validationLog -> validationLog.getCardNo().equals(confirmBindCardReq.getCardNo())).findFirst().orElse(null);
        log.info("ZyxjBankOperatorDataBaseService-doAfterBindCardSuccess,{}", JSONObject.toJSONString(vLog));
        if (vLog == null) {
            return;
        }
        if ("DEFAULT".equals(vLog.getStatusOriginal())) {
            return;
        }
        validationLogs.stream().filter(validationLog -> !validationLog.getCardNo().equals(confirmBindCardReq.getCardNo())).findFirst()
                .ifPresent(vlog -> context.addFact(DecisionInputConstant.FACT_CHECK_NEED_CHANGE_CARD, StatusEnum.SUCCESS)
                );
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
        // 如果绑卡成功，清除老的默认卡，设置当期卡为默认卡
        if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
            ValidationLog validationLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            if (null == validationLog) {
                log.warn("ZyxjBankOperatorDataBaseService-doAfterChangeCardSuccess-null,{},{}", JSONObject.toJSONString(confirmBindCardReq), JSONObject.toJSONString(result));
                return;
            }
            if (!StatusEnum.SUCCESS.name().equals(validationLog.getStatus())) {
                log.warn("ZyxjBankOperatorDataBaseService-doAfterChangeCardSuccess-FAIL,{},{}", JSONObject.toJSONString(confirmBindCardReq), JSONObject.toJSONString(validationLog));
                return;
            }
            zyxjBankOperatorDataBaseService.updateCardOriginalStatus(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        } else {
            log.warn("ZyxjBankOperatorDataBaseService-doAfterChangeCardSuccess-error,{},{}", JSONObject.toJSONString(confirmBindCardReq), JSONObject.toJSONString(result));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCardOriginalStatus(String uid, String cardNo) {
        log.info("ZyxjBankOperatorDataBaseService-updateCardOriginalStatus,{},{}", uid, cardNo);
        validationLogService.clearDefaultCardOriginal(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }

    @Override
    public String getBank() {
        return BankEnum.ZYXJBANK.name();
    }
}