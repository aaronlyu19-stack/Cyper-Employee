package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.ThirdPayParamsReq;
import cn.caijiajia.repayengine.common.req.WeChatPayParamsReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 获取三方支付参数
 * @author: wuqingwu
 * @create: 2023/09/06 17:17
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160060)
public class RepayApplyBizFlowPH160060ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private IRepayCommonTrialService repayTrialService;
    @Autowired
    private IClearingService iClearingService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {
    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160060;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "获取三方支付参数「PH160060」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayContextBo = repayContext.getBo();
        //微信支付处理
        if(repayContextBo.getPayToolItemList().stream().anyMatch(item -> PayType.WECHAT_PAY.name().equals(item.getPayType().name()))){
            List<PayToolItem> payToolItems = repayContextBo.getPayToolItemList().stream().filter(item -> PayType.WECHAT_PAY.equals(item.getPayType())).collect(Collectors.toList());
            PayToolItem payToolItem = payToolItems.get(0);
            if(StringUtils.isBlank(payToolItem.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS))){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
            }
            List<StagePlanItem> stagePlanItemList = repayContextBo.getRepaymentBillList().stream().map(BaseRepaymentBill::getStageOrderItemList)
                    .flatMap(Collection::stream).map(StageOrderItem::getStagePlanItemList)
                    .flatMap(Collection::stream).collect(Collectors.toList());

            WeChatPayParamsReq weChatPayParams = JSON.parseObject(payToolItem.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS) , WeChatPayParamsReq.class);
            DeductBill deductBill = repayContextBo.getCurrentDeductBillList().get(0);
            //获取微信支付参数
            Map<String, String> payParams = paymentClient.getAppPayParams(weChatPayParams,deductBill,stagePlanItemList,repayContext.getBo().getUid());
            if(MapUtils.isEmpty(payParams) || StringUtils.isBlank(payParams.get(CommonConst.EXTEND))
                    || StringUtils.isBlank(JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL))){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
            }
            //更新流水号
            refreshDeductBillNo(repayContextBo,deductBill.getDeductBillNo());
            //响应参数
            repayContextBo.setWeChatParams(payParams);
            return;
        }

        //支付宝支付处理
        if(repayContextBo.getPayToolItemList().stream().anyMatch(item -> PayType.ALIPAY_SDK.name().equals(item.getPayType().name()))){
            List<PayToolItem> payToolItemList = repayContextBo.getPayToolItemList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).collect(Collectors.toList());
            String thirdParamStr = payToolItemList.get(0).fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS);
            if(StringUtils.isBlank(thirdParamStr)){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
            }
            List<BaseRepaymentBill> repaymentBillList = repayContextBo.getRepaymentBillList();
            List<DeductBill> deductBillList = repayContextBo.getCurrentDeductBillList().stream().filter(item -> DeductStatus.ABORTED != item.getDeductStatus()).collect(Collectors.toList());
            if(repaymentBillList.size() != 1 || CollectionUtils.isEmpty(deductBillList) || deductBillList.size() > 1){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
            }

            ThirdPayParamsReq thirdPayParamsReq = JSON.parseObject(thirdParamStr, ThirdPayParamsReq.class);
            if(thirdPayParamsReq == null){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
            }

            DeductBill deductBill = deductBillList.get(0);
            List<MulShareInfo> mulShareInfoList = Lists.newArrayList();
            List<StagePlanItem> stagePlanItemList = repaymentBillList.stream().map(BaseRepaymentBill::getStageOrderItemList)
                    .flatMap(Collection::stream).map(StageOrderItem::getStagePlanItemList)
                    .flatMap(Collection::stream).collect(Collectors.toList());
            if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare())
                    && PayChannel.PAYMENT.name().equals(deductBill.getPayChannel().name())) {
                RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(deductBill.getRepaymentBillNo());
                boolean success = iClearingService.calcShareInfoV3ForVh300(repayTrialBill, deductBill, stagePlanItemList);
                if (!success) {
                    throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
                }
                List<ClearingBill> clearingBillList = iClearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
                saveExtendForDeprecatedShareAmount(deductBill,clearingBillList);
                if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare())) {
                    if (CollectionUtils.isEmpty(clearingBillList)) {
                        throw REExceptionUtils.newServerException(ErrorCode.MULTI_SHARE_ERROR, deductBill.getRepaymentBillNo());
                    }
                    mulShareInfoList = PaymentPerformerUtils.buildMulShareInfoList(clearingBillList);
                }
            }

            Map<String, String> payParams = paymentClient.getAppPayParams(deductBill,thirdPayParamsReq, mulShareInfoList,stagePlanItemList);
            if(MapUtils.isEmpty(payParams)){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
            }
            //更新流水号
            refreshDeductBillNo(repayContextBo,deductBill.getDeductBillNo());
            //响应参数
            repayContextBo.setThirdPayParams(payParams);

            return;
        }
        throw REExceptionUtils.newServerException(ErrorCode.COMMON_BIZFLOW_NOT_FOUND);
    }


    private void saveExtendForDeprecatedShareAmount(BaseDeductBill deductBill, List<ClearingBill> clearingBillList) {
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return;
        }
        Map<String, Integer> shareMap = clearingBillList.get(0).getClearingAmountResult();
        if (MapUtils.isEmpty(shareMap)) {
            return;
        }
        Integer bankShareAmount = shareMap.get("BANK");
        if (bankShareAmount == null) {
            return;
        }
        deductBill.fetchExtInfo().setShareAmount(bankShareAmount);
        deductBill.fetchExtInfo().setShuheAmount(deductBill.getDeductAmount() - bankShareAmount);
    }


    /**
     * 更新流水号,微信支付时deduct_bill_no原逻辑是hbloandeal传入（支付工具中payInstrumentNo），
     * 现改造为从payment返回，重新赋值payInstrumentNo
     *
     * @param repayContextBo
     * @param serialNo
     */
    private void refreshDeductBillNo(RepayApplyBo repayContextBo, String serialNo) {
        repayContextBo.getPayToolItemList().forEach(payItem -> {
            if (PayType.WECHAT_PAY.name().equals(payItem.getPayType().name()) || PayType.ALIPAY_SDK.name().equals(payItem.getPayType().name())) {
                payItem.setPayInstrumentNo(serialNo);
            }
        });
    }

}
