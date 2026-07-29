package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 获取微信支付参数
 * @author: wuqingwu
 * @create: 2022/06/02 16:00
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040041)
public class RepayApplyBizFlowPR040041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040041;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayContextBo = repayContext.getBo();
        repayContextBo.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_ORDER_V3_0_0);
        List<PayToolItem> payToolItems = repayContextBo.getPayToolItemList().stream().filter(item -> PayType.WECHAT_PAY.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(payToolItems) ){
            return createSuccessProcessResult();
        }
        if(StringUtils.isBlank(payToolItems.get(0).fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
        }
        List<StagePlanItem> stagePlanItemList = repayContextBo.getRepaymentBillList().stream().map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream).map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream).collect(Collectors.toList());
        //获取微信支付参数
        Map<String, String> payParams = paymentClient.getAppPayParamsV2(payToolItems.get(0),stagePlanItemList,repayContext.getBo().getUid());
        if(MapUtils.isEmpty(payParams) || StringUtils.isBlank(payParams.get(CommonConst.EXTEND))
                || StringUtils.isBlank(JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
        }
        //更新流水号
        refreshWeChatDeductBillno(repayContextBo,JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL));
        //响应参数
        repayContextBo.setWeChatParams(payParams);
        return createSuccessProcessResult();
    }

    /**
     * 更新流水号,微信支付时deduct_bill_no原逻辑是hbloandeal传入（支付工具中payInstrumentNo），
     * 现改造为从payment返回，重新赋值payInstrumentNo
     *
     * @param repayContextBo
     * @param serialNo
     */
    private void refreshWeChatDeductBillno(RepayApplyBo repayContextBo, String serialNo) {
        repayContextBo.getPayToolItemList().forEach(payItem -> {
            if (PayType.WECHAT_PAY.name().equals(payItem.getPayType().name())) {
                payItem.setPayInstrumentNo(serialNo);
            }
        });
    }
}
