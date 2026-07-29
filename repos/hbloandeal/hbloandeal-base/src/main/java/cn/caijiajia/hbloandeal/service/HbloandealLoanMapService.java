package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.repay.minotor.RepaySubmitRecord;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.constants.PendingRepayConstants;
import cn.caijiajia.hbloandeal.repay.enums.PendingRepaymentType;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.function.Supplier;

/**
 * 动态流程试图埋点服务公用方法
 *
 * @author 刘豪
 * @date 2023/3/30 16:13
 */

@Service
@Slf4j
public class HbloandealLoanMapService {

    public static final String BIZ_SERIAL = "bizSerial";
    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private CacheService cacheService;


    public String getUserFlowId() {
        try {
            return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getParameter("t_f");
        } catch (Exception e) {
            log.error("获取userFlowId出错", e);
            return null;
        }

    }

    public void addUnStatusBizFlowKey(String bizSerialId) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put(HbloandealServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, bizSerialId);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRY_LEND_END, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void tryLendEnd() {
    }


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRIAL_SCHEMA_END, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void trialSchemeEnd(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_HEAVY_ACCOUNT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T heavyAccountQuit(Supplier<T> supplier) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LIGHT_ACCOUNT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightAccountQuit(Supplier<T> supplier) {

        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_HEAVY_RISK_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T heavyRiskQuit(Supplier<T> supplier) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LIGHT_RISK_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightRiskQiut(Supplier<T> supplier) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_HEAVY_LEND_PLAN_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T heavyLendPlanQuit(Supplier<T> supplier) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LIGHT_LEND_ROUTE_FAILED_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightLendRouteFailedQuit(Supplier<T> supplier) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_VCODE_SEND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T securityLendVcodeSend(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_VCODE_VERIFY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T securityLendVcodeVerify(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_VALIDATE_ACCOUNT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void validateAccountQuit() {
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_VCODE_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void sendVcodeEnd() {
    }


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRYLEND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void convenientLendEnter(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String accountType) {
        if (null != accountType) {
            Map<String, String> bizData = Maps.newHashMap();
            bizData.put("accountType", accountType);
            if (null != ParameterThreadLocal.getIv()) {
                bizData.put("clientVersion", ParameterThreadLocal.getIv().toString());
            }
            bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
            bizData.put("userFlowId", getUserFlowId());
            FlowTraceContextThreadLocal.addBizData(bizData);
        }
    }


    /**
     * 填充bizNo
     */
    private static void fillBizNo() {
        try {
            if (null != FlowTraceContextThreadLocal.get() && null != FlowTraceContextThreadLocal.get().getBizData()) {
                Map<String, String> bizData = FlowTraceContextThreadLocal.get().getBizData().getBizData();
                if (null != bizData.get(BIZ_SERIAL)) {
                    FlowTraceContextThreadLocal.addNo(bizData.get(BIZ_SERIAL));
                }
            }
        } catch (Exception e) {
            log.warn("填充bizNo出错", e);
        }

    }

    /**
     * 获取bizData数据里面的bizSerial
     */
    public String getBizSerialFromBizData() {
        try {
            if (null != FlowTraceContextThreadLocal.get() && null != FlowTraceContextThreadLocal.get().getBizData()) {
                Map<String, String> bizData = FlowTraceContextThreadLocal.get().getBizData().getBizData();
                if (null != bizData.get(BIZ_SERIAL)) {
                    return bizData.get(BIZ_SERIAL);
                }
            }
        } catch (Exception e) {
            log.warn("填充bizNo出错", e);
        }
        return null;
    }

    /**
     * 展示待还--进入待还页
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_PENDING_PAGE_ENTER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T enterPendingPage(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put(BIZ_SERIAL, bizSerial);
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_DETAIL_PAGE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T repayDetailEnter(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }


    public void selectPendingPage(String uid, String repaymentType) {
        if (PendingRepaymentType.TOTAL.name().equals(repaymentType)) {
            flowTraceProxyUtil.getBean(this.getClass()).totalPendingPage(uid);
        } else {
            flowTraceProxyUtil.getBean(this.getClass()).otherDayPendingPage(uid, repaymentType);
        }
    }


    /**
     * 展示待还--进入七日待还
     */

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_PENDING_PAGE_SEVEN_DAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void otherDayPendingPage(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayEntrance) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        bizData.put("actionType", "bill");
        bizData.put("repayEntrance", repayEntrance);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 展示待还--进入借还详情
     */

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_DETAIL_PAGE_DISPLAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayDetailPageDisplay(@FlowNodeBizData(type = ContextBizDataType.UID) String uid) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        bizData.put("actionType", "bill");
        bizData.put("repayEntrance", "REPAY_DETAIL");
        FlowTraceContextThreadLocal.addBizData(bizData);

    }


    /**
     * 展示待还--进入全部待还
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_PENDING_PAGE_TOTAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void totalPendingPage(@FlowNodeBizData(type = ContextBizDataType.UID) String uid) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        bizData.put("actionType", "bill");
        bizData.put("repayEntrance", "TOTAL");
        FlowTraceContextThreadLocal.addBizData(bizData);
    }


    /**
     * 展示待还--展示待还列表
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_PENDING_PAGE_DISPLAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void displayPendingPage(@FlowNodeBizData(type = ContextBizDataType.UID) String uid) {
        fillBizNo();
    }


    /**
     * 展示待还--选择可还分期或借据
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_PENDING_PAGE_SELECT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void pickStageOrOrder(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
        fillBizNo();
    }


    /**
     * 提交还款
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_CHECK_SUBMIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T repayCheckSubmit(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
        try {
            return supplier.get();
        } finally {
            Map<String, String> bizData = Maps.newHashMap();
            bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
            bizData.put("actionType", "check");
            String repayMonitorStr = cacheService.get(repayToken + "_" + PendingRepayConstants.REPAY_MONITOR_BO);
            if (StringUtils.isNotEmpty(repayMonitorStr)) {
                RepaySubmitRecord repaySubmitRecord = JSON.parseObject(repayMonitorStr, RepaySubmitRecord.class);
                bizData.put("repayEntrance", repaySubmitRecord.getRepayEntrance());
                bizData.put("repayOrderList", repaySubmitRecord.getRepayOrderList());
                bizData.put("repayAssertType", repaySubmitRecord.getRepayAssertType());
                bizData.put("repayStagePlan", repaySubmitRecord.getRepayStagePlan());
            }
            FlowTraceContextThreadLocal.addBizData(bizData);
        }
    }

    /**
     * 提交还款申请
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_REPAY_SUBMIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T repaySubmit(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
        try {
            return supplier.get();
        } finally {
            Map<String, String> bizData = Maps.newHashMap();
            bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
            bizData.put("actionType", "submit");
            String repayMonitorStr = cacheService.get(repayToken + "_" + PendingRepayConstants.REPAY_MONITOR_BO);
            if (StringUtils.isNotEmpty(repayMonitorStr)) {
                RepaySubmitRecord repaySubmitRecord = JSON.parseObject(repayMonitorStr, RepaySubmitRecord.class);
                bizData.put("repayEntrance", repaySubmitRecord.getRepayEntrance());
                bizData.put("repayOrderList", repaySubmitRecord.getRepayOrderList());
                bizData.put("repayAssertType", repaySubmitRecord.getRepayAssertType());
                bizData.put("repayStagePlan", repaySubmitRecord.getRepayStagePlan());
            }
            FlowTraceContextThreadLocal.addBizData(bizData);
        }
    }

    /**
     * 系统提交还款申请
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_REPAY_SUBMIT_TO_RE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T repaySubmitToRe(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken, String bizSerial) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("bizSerial", bizSerial);
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }


    /**
     * 进入试算页面
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_TRIAL_PAGE_ENTER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void enterCheckSubmitPage(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
    }


    /**
     * 存在三方支付参数，唤起APP sdk
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_REPAY_SUBMIT_THIRD_PAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repaySubmitThirdPay(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
    }

    /**
     * 验证动码
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_VERIFY_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayVerifyCode(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
    }

    /**
     * 验证动码
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_RESULT_MSG, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayResultMsg(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken, RepayApplyResultMsg repayApplyResultMsg) {
        try {
            Map<String, String> bizData = Maps.newHashMap();
            bizData.put("actionType", "notice");
            bizData.put("repayAmount", String.valueOf(repayApplyResultMsg.getSuccessAmount()));
            bizData.put("status", repayApplyResultMsg.getStatus().name());
            bizData.put("message", repayApplyResultMsg.getMessage());
            bizData.put("repayOrderList", Joiner.on(",").join(repayApplyResultMsg.getStageOrderNoList()));
            bizData.put("repayStagePlan", Joiner.on(",").join(repayApplyResultMsg.getStagePlanNoList()));
            if (repayApplyResultMsg.getRepayType().isByAmount()) {
                bizData.put("assetType", "enjoyPay");
            } else {
                bizData.put("assetType", null == repayApplyResultMsg.getExtInfoMap() ? null : repayApplyResultMsg.getExtInfoMap().get("assetType"));
            }
            FlowTraceContextThreadLocal.addBizData(bizData);
        } catch (Exception e) {
            log.warn("还款结果消息埋点出错", e);
        }
    }

    /**
     * 存在三方支付参数，唤起APP sdk
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_REPAY_SUBMIT_RESULT_PAGE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repaySubmitResultPage(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken) {
    }

    /**
     * 检查DCP还款规
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_DCP_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayDcpCheck(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String repayToken, String code) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("type", code);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 反欺诈人脸
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LEND_STRATEGY_RESP_FACE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void securityRespFaceTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 补充职业信息
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SUPPLEMENT_OCCUPATION_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void supplementOccupationTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 补充婚姻信息
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SUPPLEMENT_MARRIAGE_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void supplementMarriageTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 补充收入信息
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SUPPLEMENT_INCOME_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void supplementIncomeTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 补充公司信息
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SUPPLEMENT_COMPANY_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void supplementCompanyTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 补充借款用途
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SUPPLEMENT_LEND_USE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void supplementLendUseTrack(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 执行借款居住地策略
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_DO_LEND_LOCATION_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void doLendLocationStrategy(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 统一埋点策略
     */
    public void commonTrackStrategy(String uid, String bizSerial, String bizFlowBizSerial) {
        if (StringUtil.isNotEmpty(bizSerial)) {
            doTrackStrategy(uid, bizSerial, bizFlowBizSerial);
        }
    }

    /**
     * 开始执行埋点策略
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_DO_TRACK_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void doTrackStrategy(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String bizFlowBizSerial) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put(HbloandealServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, bizFlowBizSerial);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

}
