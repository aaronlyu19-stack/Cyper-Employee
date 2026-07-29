package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;


/**
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayRouteP040028ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_ROUTE_PROCESS_NODE_P040028;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        //检查蚁盾返回的本息扣款渠道是否一致
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        StagePlanItem stagePlanItem = repayApplyBo.getStagePlanItemList().stream().findAny().get();
        String repayChannel = checkPayChannel(facts,stagePlanItem);

        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {
            repaymentBill.fetchExtInfo().setRepayChannel(StringUtils.isNotBlank(repayChannel) ? repayChannel : CommonConst.PAYMENT);
            repaymentBill.fetchExtInfo().setMultiShare(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT)));
            repaymentBill.fetchExtInfo().setPaymentDeductForFailed(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED)));

            if (CommonConst.PAYMENT.equals(repaymentBill.fetchExtInfo().getRepayChannel())) {
                String bizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE));
                repaymentBill.fetchExtInfo().setBizCode(StringUtils.isNotBlank(bizCode) ? bizCode : getDefaultBizCode(processContext.getFacts()));
            }
        });
    }

    private String checkPayChannel(Map<String, Object> facts,StagePlanItem stagePlanItem) {
        String principalRepayChannel = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL));
        if (!StringUtils.equals("accept", parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT))) || StringUtils.isBlank(principalRepayChannel)) {
            if(configFunctions.repayChannelNotByBottom(stagePlanItem.getAssetBank(), stagePlanItem.getAssetId())){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR,stagePlanItem.getAssetBank());
            }
            return CommonConst.PAYMENT;
        }
        String feeRepayChannel = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_FEE_REPAY_CHANNEL));
        if(!principalRepayChannel.equals(feeRepayChannel)){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR,feeRepayChannel);
        }
        if(CommonConst.PAYMENT.equals(principalRepayChannel) && PayType.isCard(RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE)))){
            String principalBizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE));
            String feeBizCode = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_FEE_BIZ_CODE));
            if(StringUtils.isBlank(principalBizCode) || StringUtils.isBlank(feeBizCode) || !principalBizCode.equals(feeBizCode)){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_YIDUN_CONF_ERROR,principalBizCode,feeBizCode);
            }
        }
        return principalRepayChannel;
    }

    private String getDefaultBizCode(Map<String, Object> facts) {
        StringBuilder sb = new StringBuilder((String) facts.get(RouteFactConstants.ASSET_BANK));
        return sb.append(CommonConst.BIZ_CODE_END_BAR_BK).toString();
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
