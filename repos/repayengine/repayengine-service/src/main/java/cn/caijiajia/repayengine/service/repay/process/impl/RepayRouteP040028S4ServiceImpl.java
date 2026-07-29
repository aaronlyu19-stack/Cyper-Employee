package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;


/**
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayRouteP040028S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_ROUTE_PROCESS_NODE_P040028S4;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        //检查蚁盾返回的本息扣款渠道是否一致

        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {
            if (BooleanUtils.isFalse(repaymentBill.getDecisionRoute())) {
                String repayChannel = checkPayChannel(facts,repaymentBill);
                repaymentBill.fetchExtInfo().setRepayChannel(StringUtils.isNotBlank(repayChannel) ? repayChannel : CommonConst.PAYMENT);
                repaymentBill.fetchExtInfo().setMultiShare(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT)));
                repaymentBill.fetchExtInfo().setPaymentDeductForFailed(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED)));
                repaymentBill.fetchExtInfo().setSplitProfitsType(RouteConvertUtils.parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE)));
                repaymentBill.fetchExtInfo().setNeedFundCheckDeduct(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_NEED_FUND_CHECK_DEDUCT)));
                repaymentBill.fetchExtInfo().setDdkBizCode(RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DDK_BIZCODE)));
                Boolean canSplit = RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_CAN_SPLIT));
                if(canSplit != null){
                    repaymentBill.fetchExtInfo().setCanSplit(canSplit);
                }
                if(BooleanUtils.isTrue(repaymentBill.fetchExtInfo().getMultiShare()) && BooleanUtils.isTrue(repaymentBill.fetchExtInfo().getCanSplit())){
                    repaymentBill.fetchExtInfo().setCanSplit(Boolean.FALSE);
                }
                if (CommonConst.PAYMENT.equals(repaymentBill.fetchExtInfo().getRepayChannel())) {
                    String bizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE));
                    repaymentBill.fetchExtInfo().setBizCode(StringUtils.isNotBlank(bizCode) ? bizCode : getDefaultBizCode(processContext.getFacts()));
                }
                repaymentBill.setDecisionRoute(Boolean.TRUE);
            }
        });
    }

    private String checkPayChannel(Map<String, Object> facts, BaseRepaymentBill repaymentBill) {
        String principalRepayChannel = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL));
        if (!StringUtils.equals("accept", parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT))) || StringUtils.isBlank(principalRepayChannel)) {
            if(configFunctions.repayChannelNotByBottom(repaymentBill.getAssetBank(), repaymentBill.getAssetId())){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR,repaymentBill.getAssetBank());
            }
            return CommonConst.PAYMENT;
        }
        String feeRepayChannel = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_FEE_REPAY_CHANNEL));
        if (!principalRepayChannel.equals(feeRepayChannel)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR, feeRepayChannel);
        }
        if (CommonConst.PAYMENT.equals(principalRepayChannel) && PayType.isCard(RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE)))) {
            String principalBizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE));
            String feeBizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_FEE_BIZ_CODE));
            if (StringUtils.isBlank(principalBizCode) || StringUtils.isBlank(feeBizCode) || !principalBizCode.equals(feeBizCode)) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR, principalBizCode);
            }
        }
        return principalRepayChannel;
    }

    private String getDefaultBizCode(Map<String, Object> facts) {
        String payType = (String) facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE);
        boolean packRepay = (boolean) facts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY);
        if(PayType.ALIPAY_SDK.name().equals(payType) && packRepay){
            return CommonConst.BIZ_CODE_ALI_PAY_BK;
        }
        String compensator = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR));
        if(StringUtils.isBlank(compensator)){
            return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        return compensator + CommonConst.BIZ_CODE_END_BAR_BK;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
