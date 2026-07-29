package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.ThirdPayParamsReq;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/31 14:39
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060080)
public class RepayApplyBizFlowPH060080ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private PaymentClient paymentClient;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060080;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayContextBo = repayContext.getBo();
        List<PayToolItem> payToolItems = repayContextBo.getPayToolItemList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(payToolItems) ){
            throw REExceptionUtils.newServerException(ErrorCode.ERROR,"流程异常,非支付宝支付");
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
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
        }
        BaseDeductBill baseDeductBill = baseDeductBillList.get(0);
        try {
            Map<String, String> payParams = paymentClient.getAppPayParams(baseDeductBill,thirdPayParamsReq, null,null);
            if(MapUtils.isEmpty(payParams)){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
            }
            //更新流水号
            refreshWeChatDeductBillno(repayContextBo,baseDeductBill);
            //响应参数
            repayContextBo.setThirdPayParams(payParams);
        } catch (Exception e) {
            log.warn("获取三方支付参数异常" + e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }


    /**
     * 更新流水号,支付宝支付时deduct_bill_no原逻辑是hbloandeal传入（支付工具中payInstrumentNo），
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
}
