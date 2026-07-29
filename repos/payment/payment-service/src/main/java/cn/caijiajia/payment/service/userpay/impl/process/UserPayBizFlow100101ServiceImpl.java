package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 获取可用渠道流程参数校验
 * 1.校验参数是否合法，构建：paramIllegal 参数
 *
 * @date 2021-09-01 10:39
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_100101)
public class UserPayBizFlow100101ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        return createSuccessProcessResult();
    }

    @Override
    public void initFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        // 参数非法
        addFact(userPayApplyContext, processContext);
    }

    private void addFact(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        // 参数校验结果
        checkResult(userPayApplyContext, processContext);
    }

    /**
     * 参数校验结果
     *
     * @param processContext
     */
    private void checkResult(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

        UserPayForm userPayForm = userPayApplyContext.getUserPayForm();
        // 请求参数非法
        processContext.addFact(BizFlowFactConstants.PARAM_ILLEGAL, Boolean.FALSE.toString());
        if (Objects.isNull(userPayForm)) {
            // 请求表单
            processContext.addFact(BizFlowFactConstants.PARAM_ILLEGAL, Boolean.TRUE.toString());
            return;
        }
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        if (Objects.isNull(transInfoBo.getAmount())
                || transInfoBo.getAmount() <= 0) {

            // 付款金额
            processContext.addFact(BizFlowFactConstants.PARAM_ILLEGAL, Boolean.TRUE.toString());
            return;
        }

        if (!Objects.isNull(transInfoBo.getDesignatedChannelEnum())) {
            // 外部指定渠道
            return;
        }

        UserInfoBo userInfoBo = userPayApplyContext.getUserInfo();
        BankCardInfoBo bankCardInfoBo = userPayApplyContext.getBankCardInfo();
        if (StringUtils.isAnyBlank(userInfoBo.getUid(), bankCardInfoBo.getBankNameFullParam())) {
            // uid，银行卡名称
            processContext.addFact(BizFlowFactConstants.PARAM_ILLEGAL, Boolean.TRUE.toString());
            return;
        }

        if (Objects.isNull(bankCardInfoBo.getCardType())) {
            // 银行卡类型
            processContext.addFact(BizFlowFactConstants.PARAM_ILLEGAL, Boolean.TRUE.toString());
            return;
        }

    }

}
