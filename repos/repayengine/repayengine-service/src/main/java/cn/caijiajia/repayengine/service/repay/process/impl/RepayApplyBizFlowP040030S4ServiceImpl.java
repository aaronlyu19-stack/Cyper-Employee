package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040030S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030;
    }

    @Override
    public void destroy() {

    }

    /**
     * 还款金额及规则校验
     * 1 校验还款金额
     * 2 有担保费的还款单必须有银行卡支付作为兜底支付方式
     *      新增：支付宝sdk支付也支持有担保费的还款单。2021年10月13日16:07:58
     *      新增：微信支付也支持有担保费的还款单。2023年02月24日14:50:31
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            // 有担保费的情况下校验有银行卡
            RepayApplyBo repayApplyBo = repayContext.getBo();
            List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
            List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
            List<PayToolItem> reservedPayToolList = payToolItemList.stream().filter(
                    item -> PayType.DEBIT_CARD == item.getPayType() || PayType.WECHAT_PAY == item.getPayType()
                    || PayType.ALIPAY_SDK == item.getPayType() || PayType.ALIPAY_API == item.getPayType()).collect(Collectors.toList());
            repaymentBillList.forEach(repaymentBill -> {
                if (BooleanUtils.isTrue(repaymentBill.getDecisionRoute())) {
                    Integer totalAmount = repaymentBill.fetchExtInfo().getPlansAmount();

                    if (totalAmount != repaymentBill.getRepayAmount() && BooleanUtils.isNotTrue(repaymentBill.fetchExtInfo().getLightAsset()) && !configFunctions.dadiAsset(repaymentBill.getAssetBank())) {
                        log.warn("还款和试算金额不一致，试算金额为：" + totalAmount + "， 还款金额为：" + repaymentBill.getRepayAmount());
                        throw REExceptionUtils.newClientException(ErrorCode.REPAY_AND_TRIAL_AMOUNT_NOT_EQUAL, totalAmount, repaymentBill.getRepayAmount());
                    }

                    if (CollectionUtils.size(payToolItemList) == 1
                            && (PayType.AO_OFFLINE_PAY.equals(payToolItemList.get(0).getPayType()) || PayType.FUND_OFFLINE_PAY.equals(payToolItemList.get(0).getPayType()))) {
                        return;
                    }

                    if (wechatPayNotCheckWarrayFee(payToolItemList, repaymentBill.getAssetBank().name())) {
                        return;
                    }

                    if (ObjectUtils.defaultIfNull(repaymentBill.fetchExtInfo().getWarrantyFeeAmount(), 0) > 0
                            && CollectionUtils.isEmpty(reservedPayToolList)) {
                        log.warn("包含担保费的订单未找到有效的支付方式，bizSerial = " + repayContext.getReq().getBizSerial());
                        throw REExceptionUtils.newClientException(ErrorCode.REPAY_WARRANTY_FEE_BILL_PAY_UNSUPPORTED, repayContext.getReq().getBizSerial());
                    }
                    repaymentBill.setDecisionRoute(Boolean.TRUE);
                }
            });
        } catch (Exception e) {
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    /**
     * 系统最原始设计是只要有担保费（默认会拆单）不支持微信支付，前端有个总的配置开关，
     * 前端配置可以使用微信支付的资方 ["BOSC","HFB","BQD","ZYB","ZAB","SELF","FOCUS_LOAN","YUECAI","TBJ"]
     * 由于青岛新增支持保费，且原始支持微信还款，类似情况需要跳过担保费验证
     */
    private boolean wechatPayNotCheckWarrayFee(List<PayToolItem> payToolItemList, String bank) {
        if (CollectionUtils.size(payToolItemList) == 1
                && PayType.WECHAT_PAY.equals(payToolItemList.get(0).getPayType())) {
            List<String> bankList = configs.getNoCardRepaySkipCheckWarrayfeeBanks();
            return CollectionUtils.isNotEmpty(bankList) && bankList.contains(bank);
        }
        return false;
    }
}
