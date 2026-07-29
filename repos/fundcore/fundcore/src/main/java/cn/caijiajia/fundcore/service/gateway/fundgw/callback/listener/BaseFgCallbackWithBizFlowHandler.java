package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 通过决策流处理回调事务
 *
 * @Author wangjingyuan
 * @Date 2019-12-16 10:31
 * @Version 1.0
 **/
@Slf4j
public abstract class BaseFgCallbackWithBizFlowHandler implements FundGwCallbackHandler {

    @Autowired
    protected Configs configs;

    @Autowired
    protected RepayConfigs repayConfigs;

    /**
     * 处理拉起决策流的回调
     *
     * @param event
     * @return
     */
    @Override
    public String handle(FundGwCallbackEvent event) {
        return handleInternal(event);
    }

    /**
     * 获取bsKey
     *
     * @param event
     * @return
     */
    protected String getBsKey(FundGwCallbackEvent event) {
        BankEnum bank = event.getBank();
        BizSupportEnum bizSupport = event.getBizSupport();
        // 获取业务流key
        String bsKey;
        switch (bizSupport) {
            case CREDIT_NOTIFY:
                bsKey = configs.getCreaditProcessBsKey().get(bank.name());
                break;
            case CREDIT_NOTIFY_BY_LEND:
            case LIMIT_CHANGES_NOTIFY:
            case LIMIT_ADJUST_CALL_BACK:
            case LEND_APPROVAL_NOTIFY:
            case LEND_NOTIFY:
                bsKey = configs.getLendBsKey().get(bank.name());
                break;
            case CREDIT_PORTRAIT_NOTIFY:
            case UNITE_RISK_CONTROL:
                bsKey = configs.getUniteRiskControlBsKey().get(bank.name());
                break;
            case REPAY_NOTIFY:
                bsKey = repayConfigs.getRepayBizkey().get(bank.name());
                break;
            case REPAY_PLAN_NOTIFY:
                Map<String, String> syncRepayInfoBsKey = configs.getSyncLoanStageBsKey();
                bsKey = syncRepayInfoBsKey.get(bank.name());
                break;
            case BATCH_DEDUCT_NOTIFY:
            case SETTEL_APPLY_NOTIFY:
            case USER_APPLY_INFO_NOTIFY:
            case EQUITY_NOTIFY:
                bsKey = "null";
                break;
            default:
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "未查询到回调相关方法");
        }
        return bsKey;
    }

    /**
     * 内部处理回调事件
     *
     * @param event
     * @return
     */
    protected abstract String handleInternal(FundGwCallbackEvent event);


    /**
     * 获取当前回调的执行process
     *
     * @return
     */
    protected String getCurProcessBeanName() {
        return null;
    }

}
