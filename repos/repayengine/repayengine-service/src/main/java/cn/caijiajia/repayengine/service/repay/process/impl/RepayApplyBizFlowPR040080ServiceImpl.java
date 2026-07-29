package cn.caijiajia.repayengine.service.repay.process.impl;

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
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 获取三方支付参数
 * @author: wuqingwu
 * @create: 2022/06/02 16:40
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040080)
public class RepayApplyBizFlowPR040080ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private ModelMapper modelMapper;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040080;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayContextBo = repayContext.getBo();
        List<PayToolItem> payToolItems = repayContextBo.getPayToolItemList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(payToolItems) ){
            return createSuccessProcessResult();
        }
        if(StringUtils.isBlank(payToolItems.get(0).fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
        }
        List<BaseRepaymentBill> repaymentBillList = repayContextBo.getRepaymentBillList();
        List<BaseDeductBill> baseDeductBillList = repayContextBo.getCurrentDeductBillList().stream().filter(item -> DeductStatus.ABORTED != item.getDeductStatus()).collect(Collectors.toList());
        if(repaymentBillList.size() != 1 || CollectionUtils.isEmpty(baseDeductBillList) || baseDeductBillList.size() > 1){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
        }

        ThirdPayParamsReq thirdPayParamsReq = JSON.parseObject(payToolItems.get(0).fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS) , ThirdPayParamsReq.class);
        if(thirdPayParamsReq == null){
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
        }
        BaseDeductBill baseDeductBill = baseDeductBillList.get(0);
        List<MulShareInfo> mulShareInfoList = Lists.newArrayList();
        List<StagePlanItem> stagePlanItemList = repaymentBillList.stream().map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream).map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream).collect(Collectors.toList());
        if (BooleanUtils.isTrue(baseDeductBill.fetchExtInfo().getMultiShare())
                && !BankEnum.CCICBANK.equals(baseDeductBill.getAssetBank())
                && !BankEnum.FUQIHXB.equals(baseDeductBill.getAssetBank())
                && PayChannel.PAYMENT.name().equals(baseDeductBill.getPayChannel().name())) {
            RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(baseDeductBill.getRepaymentBillNo());
            DeductBill deductBill = new DeductBill();
            modelMapper.map(baseDeductBill, deductBill);
            boolean success = iClearingService.calcShareInfoV3ForVh300(repayTrialBill, deductBill, stagePlanItemList);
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

        Map<String, String> payParams = paymentClient.getAppPayParams(baseDeductBill,thirdPayParamsReq, mulShareInfoList,stagePlanItemList);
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
     */
    private void refreshWeChatDeductBillno(RepayApplyBo repayContextBo, BaseDeductBill baseDeductBill) {
        repayContextBo.getPayToolItemList().forEach(payItem -> {
            if (PayType.ALIPAY_SDK.name().equals(payItem.getPayType().name())) {
                payItem.setPayInstrumentNo(baseDeductBill.getDeductBillNo());
            }
        });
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
