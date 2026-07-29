package cn.caijiajia.fundcore.service.fundcore.common.inter;


import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransCodeEnum;

import java.util.List;

public interface IOperatorDataBase extends IBankName {
    // 人行查询到结果后操作
    void doAfterPortraitQuery(ProcessContext context);

    /**
     * try绑卡前操作
     *
     * @param context
     */
    void doBeforeTryBindCard(ProcessContext context);

    // 绑卡成功后操作
    void doAfterBindCardSuccess(ProcessContext context);

    // 换绑卡成功后操作
    void doAfterChangeCardSuccess(ProcessContext context, ConfirmBindCardResult result);

    // 绑卡失败后操作
    void doAfterBindCardFail(ProcessContext context);

    // 影像检查失败后操作
    void doAfterCheckImageFail(ProcessContext context);

    // 注册成功后操作
    void doAfterUserRegisterSuccess(ProcessContext context);

    // 注册失败后操作
    void doAfterUserRegisterFail(ProcessContext context);

    // 授信成功后操作
    void doAfterCreditSuccess(ProcessContext context);

    // 授信失败后操作
    void doAfterCreditFail(ProcessContext context);

    // 借款成功后操作
    void doAfterLendSuccess(ProcessContext context);

    // 借款失败后操作
    void doAfterLendFail(ProcessContext context);

    // 还款成功后操作
    void doAfterRepaySuccess(ProcessContext context, TransLog transLog);

    // 还款更新完transLog后操作
    void doAfterRepayOver(ProcessContext context);

    // 对特殊的结果单独处理
    void doHandleSpecificResult(ProcessContext context, IBaseResult baseResult, TransCodeEnum transCodeEnum);

    // 取数新增一个操作方法, 适用于不改动业务流的情景，增加一个取数操作
    void doObtainData(ProcessContext context);

    // 三方分账之后的操作
    void doAfterSplitAmount(RepayResult repayResult, List<Integer> stageNos);

    // 还款资方入账前操作
    void doBeforeRepayCharge(ProcessContext context);

    // 还款资方入账成功操作
    void doAfterRepayChargeSuccess(ProcessContext context);

    // 还款通知后处理
    void doAfterIncomeNotify(IncomeNotify incomeNotify);

    void doAfterLendFinish(ProcessContext context);

}
