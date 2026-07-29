package cn.caijiajia.feecalculator.service.v3.repaytrial;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialVirtuallyReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.*;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author zhangxin
 * @date 2021-01-20 17:52
 */
@Slf4j
@Service
public class RepayTrialBizFlowService {

    public static final String REPAY_V4_GRAY_FLAG = "GRAY_FLAG";
    public static final String REPAY_V4_GRAY_FLAG_VAL = "V4_FLOW";

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private BizflowGrayService bizflowGrayService;
    @Autowired
    private Configs configs;

    public OrderRepayBizFlowContext orderRepayTrialContext(RepaymentTrialReqV3 repaymentTrialReqV3) {
        OrderRepayBizFlowContext repayBizFlowContext = OrderRepayBizFlowContext.builder()
                .logId(IDUtils.genUUID())
                .repaymentTrialReqV3(repaymentTrialReqV3)
                .build();

        try {
            String bizSerial = UUID.randomUUID().toString();
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAYMENT_TRIAL_V3);
            BizflowResp bizflowResp = bizflowGrayService.runBizflowV15(bizFlowConfig.getBizKey(), bizSerial, () -> repayBizFlowContext);
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
            }

        } catch (Exception e) {
            LogUtil.logBase64(log, true, "orderRepayTrialContextReq", LogUtil.buildSparkingIn("REPAY", repayBizFlowContext));
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), e.getMessage());
        }

        return repayBizFlowContext;
    }
    public RepaymentTrialRespV3 orderRepayTrialContextV4(RepaymentTrialReqV3 repaymentTrialReqV3) {
        String bizSerial = UUID.randomUUID().toString();
        OrderRepayBizFlowContextV4 contextV4 = OrderRepayBizFlowContextV4.builder()
                .repaymentTrialReqV3(repaymentTrialReqV3)
                .build();
        contextV4.setBizSerial(bizSerial);
        try {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAYMENT_TRIAL_V4);
            BizflowResp bizflowResp = bizflowGrayService.runBizflowV15(bizFlowConfig.getBizKey(), bizSerial, () -> contextV4);
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
            }
            return contextV4.getRepaymentTrialRespV3();
        } catch (Exception e) {
            LogUtil.logBase64(log, true, "orderRepayTrialContextReq", LogUtil.buildSparkingIn("REPAY", contextV4));
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), e.getMessage());
        }
    }

    @FlowNode(nodeId = Constants.HEAVY_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public RepaymentTrialRespV3 orderRepayTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) RepaymentTrialReqV3 repaymentTrialReqV3) {
        // 动态视图场景埋点
        CommonService.flowAddData(repaymentTrialReqV3.getFlowScene());
        boolean isGray = isGray(repaymentTrialReqV3.getExtraInfo());
        RepaymentTrialRespV3 repaymentTrialRespV3;
        if (isGray) {
            repaymentTrialRespV3 = orderRepayTrialContextV4(repaymentTrialReqV3);
        } else {
            OrderRepayBizFlowContext context = orderRepayTrialContext(repaymentTrialReqV3);
            repaymentTrialRespV3 = context.getRepaymentTrialRespV3();
        }
        trialResultCheck(repaymentTrialReqV3, repaymentTrialRespV3);
        return repaymentTrialRespV3;
    }

    private boolean isGray(JSONObject extraInfo) {
        if (extraInfo == null) {
            return false;
        }
        return extraInfo.containsKey(REPAY_V4_GRAY_FLAG) && extraInfo.getString(REPAY_V4_GRAY_FLAG).equals(REPAY_V4_GRAY_FLAG_VAL);
    }

    /**
     * 试算相关校验
     * @param repaymentTrialReqV3
     * @param repaymentTrialRespV3
     */
    private void trialResultCheck(RepaymentTrialReqV3 repaymentTrialReqV3, RepaymentTrialRespV3 repaymentTrialRespV3) {

    }


    public BillRepayBizFlowContext billRepayTrialContext(BillRepaymentTrialReq billRepaymentTrialReq) {
        String bizSerial = UUID.randomUUID().toString();
        BillRepayBizFlowContext repayBizFlowContext = BillRepayBizFlowContext.builder()
                .logId(bizSerial)
                .repaymentTrialReqV3(billRepaymentTrialReq)
                .build();
        try {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAYMENT_BILL_TRIAL_V3); // FIXME 灰度控制v3、v4
            BizflowResp bizflowResp = bizflowGrayService.runBizflowV15(bizFlowConfig.getBizKey(), bizSerial, () -> repayBizFlowContext);

            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
            }

        } catch (Exception e) {
            LogUtil.logBase64(log, true, "billRepayTrialContextReq", LogUtil.buildSparkingIn("REPAY", repayBizFlowContext));
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), e.getMessage());
        }

        return repayBizFlowContext;
    }

    public BillRepaymentTrialResp billRepayTrialContextV4(BillRepaymentTrialReq billRepaymentTrialReq) {
        String bizSerial = UUID.randomUUID().toString();
        StmtRepayBizFlowContextV4 repayBizFlowContext = StmtRepayBizFlowContextV4.builder()
                .repaymentTrialReqV3(billRepaymentTrialReq)
                .build();
        repayBizFlowContext.setBizSerial(bizSerial);
        try {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAYMENT_BILL_TRIAL_V4);
            BizflowResp<StmtRepayBizFlowContextV4> bizflowResp = bizflowGrayService.runBizflowV15(bizFlowConfig.getBizKey(), bizSerial, () -> repayBizFlowContext);

            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
            }

        } catch (CjjClientException e) {
            LogUtil.logBase64(log, true, "billRepayTrialContextReq", LogUtil.buildSparkingIn("REPAY", repayBizFlowContext));
            throw new CjjClientException(e.getCode(), e.getMessage());
        } catch (Exception e) {
            LogUtil.logBase64(log, true, "billRepayTrialContextReq", LogUtil.buildSparkingIn("REPAY", repayBizFlowContext));
            throw new CjjClientException(e);
        }

        return repayBizFlowContext.getBillRepaymentTrialResp();
    }

    @FlowNode(nodeId = Constants.HEAVY_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public BillRepaymentTrialResp billRepayTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) BillRepaymentTrialReq billRepaymentTrialReq) {
        // 动态视图场景埋点
        CommonService.flowAddData(billRepaymentTrialReq.getFlowScene());
        boolean isGray = isGray(billRepaymentTrialReq.getExtraInfo());
        if (isGray) {
            return billRepayTrialContextV4(billRepaymentTrialReq);
        } else {
            BillRepayBizFlowContext context = billRepayTrialContext(billRepaymentTrialReq);
            return context.getBillRepaymentTrialResp();
        }
    }

    public RepaymentTrialVirtuallyRespV3 orderVirtuallyRepayTrial(RepaymentTrialVirtuallyReqV3 virtuallyReqV3) {
        OrderRepayBizFlowContext context = orderVirtuallyRepayTrialContext(virtuallyReqV3);
        return context.getVirtuallyRespV3();
    }

    public OrderRepayBizFlowContext orderVirtuallyRepayTrialContext(RepaymentTrialVirtuallyReqV3 virtuallyReqV3) {
        OrderRepayBizFlowContext repayBizFlowContext = OrderRepayBizFlowContext.builder()
                .logId(IDUtils.genUUID())
                .virtuallyReqV3(virtuallyReqV3)
                .build();

        try {
            String bizSerial = UUID.randomUUID().toString();
            BizflowResp bizflowResp;
            BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.REPAY_TRIAL_VIRTUALLY_V3;
            if (bizflowGrayService.isGray(bizFlowKeyEnum)) {
                bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, () -> repayBizFlowContext);
            } else {
                BizFlowReq<OrderRepayBizFlowContext> executeReq = new BizFlowReq<>();
                executeReq.setBizKey("fc-repayTrialV3-virtually");
                executeReq.setBizSerial(bizSerial);
                executeReq.setRequestParam(repayBizFlowContext);
                log.info("fc-repayTrialV3-virtually:bizSerial:{}", bizSerial);
                bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
            }
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                throw new CjjClientException(ErrorCode.ERR_VIRTUALLY_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
            }

        } catch (Exception e) {
            LogUtil.logBase64(log, true, "RepaymentTrialVirtuallyReqV3", LogUtil.buildSparkingIn("REPAY", repayBizFlowContext));
            throw new CjjClientException(ErrorCode.ERR_VIRTUALLY_REPAYMENT_TRAIL.getCode(), e.getMessage());
        }

        return repayBizFlowContext;
    }
}
