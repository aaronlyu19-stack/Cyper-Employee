package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.ThirdPayParamsReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.AliPaySDKTool;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 三方支付获取参数
 * @author: wuqingwu
 * @create: 2021/10/08 16:12
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE030980ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayCommonTrialService repayTrialService;
    @Autowired
    private IClearingService iClearingService;
    @Autowired
    private RepayEngineFunctions functions;


    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030980;
    }

    @Override
    public void destroy() {

    }
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayContextBo = repayContext.getBo();
        List<RepayApplyReq.PayTool> payToolItemList = repayContext.getReq().getPayToolList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(payToolItemList)){
            return createSuccessProcessResult();
        }

        List<BaseDeductBill> baseDeductBillList = Lists.newArrayList();
        repayContextBo.getRepaymentBillList().forEach(repaymentBill -> baseDeductBillList.addAll(repaymentBill.getDeductBillList()));
        List<BaseDeductBill> aliPayDeductBillList = baseDeductBillList.stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(aliPayDeductBillList) ){
            return createSuccessProcessResult();
        }
        if(aliPayDeductBillList.size() != 1 ){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
        }
        if(StringUtils.isBlank(payToolItemList.get(0).fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
        }


        ThirdPayParamsReq thirdPayParamsReq = JSON.parseObject(payToolItemList.get(0).fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS) , ThirdPayParamsReq.class);
        if(thirdPayParamsReq == null){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
        }
        //三方支付只允许有一个扣款单，此处取第一项。
        BaseDeductBill baseDeductBill = aliPayDeductBillList.get(0);
        List<MulShareInfo> mulShareInfoList = Lists.newArrayList();
        if (BooleanUtils.isTrue(baseDeductBill.fetchExtInfo().getMultiShare())
                && PayChannel.PAYMENT.name().equals(baseDeductBill.getPayChannel().name())) {
            DeductBill deductBill = new DeductBill();
            modelMapper.map(baseDeductBill, deductBill);
            List<DeductBillStageOrderComponent> stageOrderComponentList = baseDeductBill.fetchExtInfo().getRepayStagePlanInfo();
            boolean success = iClearingService.calcShareInfoV3MultiOrder(repayContext.getStageOrderWrapperList(), repayContext.getStageOrderContextMap(), deductBill, stageOrderComponentList);
            if (!success) {
                throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
            }
            List<ClearingBill> clearingBillList = iClearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
            saveExtendForDeprecatedShareAmount(baseDeductBill,clearingBillList);
            if (BooleanUtils.isTrue(baseDeductBill.fetchExtInfo().getMultiShare())) {
                if (CollectionUtils.isEmpty(clearingBillList)) {
                    throw REExceptionUtils.newServerException(ErrorCode.MULTI_SHARE_ERROR, deductBill.getRepaymentBillNo());
                }
                mulShareInfoList = PaymentPerformerUtils.buildMulShareInfoList(clearingBillList);
            }
        }
        if (StringUtils.isBlank(baseDeductBill.getDeductBillExtInfo().getBizCode())) {
            baseDeductBill.getDeductBillExtInfo().setBizCode(functions.findAliPayBizCode(baseDeductBill.fetchExtInfo(),baseDeductBill.getAssetBank()));
        }
        Map<String, String> payParams = paymentClient.getAppPayParams(baseDeductBill,thirdPayParamsReq, mulShareInfoList,null);
        if(MapUtils.isEmpty(payParams)){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
        }
        //更新流水号
        refreshWeChatDeductBillno(repayContextBo,baseDeductBill);
        //响应参数
        repayContextBo.setThirdPayParams(payParams);
        return createSuccessProcessResult();
    }


    /**
     * 更新流水号,微信支付时deduct_bill_no原逻辑是hbloandeal传入（支付工具中payInstrumentNo），
     * 现改造为从payment返回，重新赋值payInstrumentNo
     * hbloandeal传入支付工具中payInstrumentNo无意义，此处修改保证兼容老逻辑。
     * @param repayContextBo
     */
    private void refreshWeChatDeductBillno(RepayApplyBo repayContextBo, BaseDeductBill baseDeductBill) {
        repayContextBo.getRepaymentBillHandleForDcpList().forEach(repaymentBillHandleForDcp -> {
            repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().forEach( payToolItem -> {
                if(PayType.ALIPAY_SDK.name().equals(payToolItem.getPayType().name())){
                    AliPaySDKTool aliPaySDKTool = (AliPaySDKTool) payToolItem;
                    aliPaySDKTool.setBizSerial(baseDeductBill.getDeductBillNo());
                }
            });
        });

        baseDeductBill.getPayToolItem().setPayInstrumentNo(baseDeductBill.getDeductBillNo());
        baseDeductBill.getPayToolItem().setPayNo(baseDeductBill.getDeductBillNo());
    }

    private void saveExtendForDeprecatedShareAmount(BaseDeductBill deductBill,List<ClearingBill> clearingBillList) {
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
}
