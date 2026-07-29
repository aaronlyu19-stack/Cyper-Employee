package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IOperatorDataBase;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OperatorDataBaseAdapter implements IOperatorDataBase {

    protected static final List<StatusEnum> BIZ_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Override
    public void doAfterPortraitQuery(ProcessContext context) {

    }

    @Autowired
    protected CreditPortraitService creditPortraitService;

    @Autowired
    protected ValidationLogService validationLogService;

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected CreditInfoService creditInfoService;

    @Override
    public String getBank() {
        return "DEFAULT";
    }

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterChangeCardSuccess(ProcessContext context, ConfirmBindCardResult result) { return;}

    @Override
    public void doAfterBindCardFail(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterCheckImageFail(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterUserRegisterSuccess(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterUserRegisterFail(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterCreditFail(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterLendFail(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {
        return;
    }

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        return;
    }

    @Override
    public void doHandleSpecificResult(ProcessContext context, IBaseResult baseResult, TransCodeEnum transCodeEnum) {
        return;
    }

    @Override
    public void doObtainData(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterSplitAmount(RepayResult repayResult, List<Integer> stageNos) {
        return;
    }

    @Override
    public void doBeforeRepayCharge(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterRepayChargeSuccess(ProcessContext context) {
        return;
    }

    @Override
    public void doAfterIncomeNotify(IncomeNotify incomeNotify) {
        return;
    }

    @Override
    public void doAfterLendFinish(ProcessContext context) {
        return;
    }

}

