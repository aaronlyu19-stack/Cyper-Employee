package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.ThirdPayParamsReq;
import cn.caijiajia.repayengine.common.req.WeChatPayParamsReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.WeChatPayTool;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 获取三方支付参数
 * @author: wuqingwu
 * @create: 2024/04/08 14:49
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160060)
public class RepayApplyBizFlowPE160060ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160060;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "获取三方支付参数「PE160060」异常");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyReq repayContextReq = repayContext.getReq();
        RepayApplyBo repayContextBo = repayContext.getBo();
        //微信支付处理
        if(repayContextReq.getPayToolList().stream().anyMatch(item -> PayType.WECHAT_PAY.name().equals(item.getPayType().name()))){
            RepayApplyReq.PayTool weChatPayTool = repayContextReq.getPayToolList().stream().filter(item -> PayType.WECHAT_PAY.equals(item.getPayType())).findAny().get();
            if(StringUtils.isBlank(weChatPayTool.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS))){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
            }
            WeChatPayParamsReq weChatPayParams = JSON.parseObject(weChatPayTool.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS) , WeChatPayParamsReq.class);
            if(weChatPayParams == null){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
            }
            DeductBill deductBill = repayContextBo.getCurrentDeductBillList().stream().filter(item -> PayType.WECHAT_PAY.equals(item.getPayType())).findAny().get();
            //获取微信支付参数
            weChatPayParams.setBizCode(deductBill.fetchExtInfo().getBizCode());
            Map<String, String> payParams = paymentClient.getAppPayParams(weChatPayParams,deductBill,null,repayContext.getBo().getUid());
            if(MapUtils.isEmpty(payParams) || StringUtils.isBlank(payParams.get(CommonConst.EXTEND))
                    || StringUtils.isBlank(JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL))){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
            }
            //更新流水号
            refreshDeductBillNo(repayContextBo,deductBill.getDeductBillNo(),PayType.WECHAT_PAY);
            //响应参数
            repayContextBo.setWeChatParams(payParams);
            return;
        }
        //支付宝支付处理
        if(repayContextReq.getPayToolList().stream().anyMatch(item -> PayType.ALIPAY_SDK.name().equals(item.getPayType().name()))){
            RepayApplyReq.PayTool aliPayTool = repayContextReq.getPayToolList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).findAny().get();
            String thirdParamStr = aliPayTool.fetchExtInfoMap().get(CommonConst.THIRD_PAY_PARAMS);
            if(StringUtils.isBlank(thirdParamStr)){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
            }
            ThirdPayParamsReq thirdPayParamsReq = JSON.parseObject(thirdParamStr, ThirdPayParamsReq.class);
            if(thirdPayParamsReq == null){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
            }

            DeductBill deductBill = repayContextBo.getCurrentDeductBillList().stream().filter(item -> PayType.ALIPAY_SDK.equals(item.getPayType())).findAny().get();
            Map<String, String> payParams = paymentClient.getAppPayParams(deductBill,thirdPayParamsReq, null,null);
            if(MapUtils.isEmpty(payParams)){
                throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
            }
            //更新流水号
            refreshDeductBillNo(repayContextBo,deductBill.getDeductBillNo(),PayType.ALIPAY_SDK);
            //响应参数
            repayContextBo.setThirdPayParams(payParams);
        }
    }

    private void refreshDeductBillNo(RepayApplyBo bo, String bizSerial,PayType payType) {
        bo.getRepaymentBillHandleForDcpList().forEach(repaymentBillHandleForDcp -> {
            repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().forEach( payToolItem -> {
                if(payType.name().equals(payToolItem.getPayType().name())){
                    payToolItem.setPayInstrumentNo(bizSerial);
                }
            });
        });
    }

}
