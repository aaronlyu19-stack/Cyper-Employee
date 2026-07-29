package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.WeChatPayTool;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 获取微信支付参数
 * @author: wuqingwu
 * @create: 2021/08/18 10:02
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE030810ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030810;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_BY_ROUTE, Boolean.TRUE);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "还享花获取微信支付参数「PE030810」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyReq repayContextReq = repayContext.getReq();
        List<RepayApplyReq.PayTool> payToolItems = repayContextReq.getPayToolList().stream().filter(item -> PayType.WECHAT_PAY.equals(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(payToolItems)){
            return;
        }
        if(StringUtils.isBlank(payToolItems.get(0).fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_TOOL_NOT_FOUND);
        }
        //获取微信支付参数
        Map<String, String> payParams = paymentClient.getAppPayParamsV2EP(payToolItems.get(0),repayContext.getBo());
        if(MapUtils.isEmpty(payParams) || StringUtils.isBlank(payParams.get(CommonConst.EXTEND))
                || StringUtils.isBlank(JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL))){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
        }
        //更新流水号
        refreshWeChatDeductBillNo(repayContext.getBo(),JSON.parseObject(payParams.get(CommonConst.EXTEND)).getString(CommonConst.BIZ_SERIAL));
        //响应参数
        repayContext.getBo().setWeChatParams(payParams);
    }

    private void refreshWeChatDeductBillNo(RepayApplyBo bo, String bizSerial) {
        bo.getRepaymentBillHandleForDcpList().forEach(repaymentBillHandleForDcp -> {
            repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().forEach( payToolItem -> {
                if(PayType.WECHAT_PAY.name().equals(payToolItem.getPayType().name())){
                    WeChatPayTool weChatPayTool = (WeChatPayTool) payToolItem;
                    weChatPayTool.setBizSerial(bizSerial);
                }
            });
        });
    }


}