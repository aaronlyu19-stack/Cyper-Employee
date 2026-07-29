package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Supplier;

/**
 * 动态流程试图埋点服务公用方法
 *
 * @author 刘豪
 * @date 2023/3/17 16:13
 */

@Service
public class LoanMapService {

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_ACCOUNT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T heavyAccount(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_ACCOUNT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightAccount(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_RISKBLOCK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T heavyRiskBlock(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_RISKBLOCK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightRiskBlock(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_VALIDATE_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendValidateQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_LEND_SCHEMA_FEE_CALC, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lightPreLoan(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_VALIDATE_STRATEGY_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void fundValidateStrategyQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SECOND_LOAN_AUDIT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void secondLoanAuditQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LOAN_HOLD_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void needHold(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LOAN_AUDIT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void loanAuditQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String bizScene)  {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("rejectScene", bizScene);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_VALIDATE_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void fundValidStrategy(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_VALIDATE_FUND_PARAMETER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void validateFundParameterValid(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String checkName)  {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("checkName", checkName);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_VALIDATE_FUND_PARAMETER_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void validateFundParameterQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String checkName)  {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("checkName", checkName);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DCP_CHECK_VALID_PARAMS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void validateDcpFundParameter(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String checkName)  {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("checkName", checkName);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DCP_CHECK_VALID_PARAMS_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void validateDcpFundParameterQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String checkName)  {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("checkName", checkName);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_TO_LIGHT_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void heavyToLightQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }


    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_ROUTE_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T asyncLendRoute(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String bizScene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRoutType", bizScene);
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }


    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SECOND_LOAN_AUDIT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void reAuditStrategy(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial)  {
    }


    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_COMMON_LOAN_AUDIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  lendAuditV2(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * 小贷放款
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_PATH_FOUCOUSLOAN, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  fundPathFocusLoan(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * 小贷放款
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_PATH_FOUCOUSLOAN, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void fundPathFocusLoanDcp(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 重建订单
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_REBUILD_BANK_ROUTER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  rebuildLendRoute(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String bizScene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRoutType", bizScene);
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }

    /**
     * 轮询放款重路由
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_RESELECT_BANK_ROUTER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T reselectLendRoute(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String bizScene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRoutType", bizScene);
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }
    /**
     * 执行放款
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_BANK_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T leBankLend(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * 借款轻资产路由
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_ROUTE_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  lightRouteStrategy(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }


    /**
     * 预借款轻资产-贷中导流授信
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_EXCUTE_MATRIX_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T lightPreLoanApply(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * DCP-选择放款资方
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DCP_SELECT_BANK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T selectDcpBank(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, boolean reselectBank) {
        Map<String, String> bizData = Maps.newHashMap();
        if(Boolean.TRUE.equals(reselectBank)){
            bizData.put("dcpSelectType", LoanServiceMapLeSceneEnum.DCP_SELECT_BANK_RESELECT.getCode());
        }else{
            bizData.put("dcpSelectType",  LoanServiceMapLeSceneEnum.DCP_SELECT_BANK_NORMAL.getCode());
        }
        FlowTraceContextThreadLocal.addBizData(bizData);
        return supplier.get();
    }

    /**
     * 预借款轻资产-贷中导流授信-审核退出
     */

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_EXCUTE_MATRIX_APPLY_QUIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lightPreLoanApplyQuit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 重转轻成功
     */

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_TO_LIGHT_SUCCESS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void heavyToLightSuccess(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 重转轻失败
     */

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_TO_LIGHT_FAILED, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void heavyToLightFailed(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 降额通过修改金额
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_AMOUNT_UPDATE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void reduceLendUpdateAmount(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 降额通过修改金额(额度恢复)
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CANCEL_DEDUCT_AVAILABLE_LIMIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void cancelDeductAvailableLimit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String scene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("flowScene", scene);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 取消核心订单
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CANCEL_LOAN_CORE_ORDER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void cancelLoanCoreOrder(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 借款方案校验-降额通过
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_SOLUTION_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendSolutionCheckReduce(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("checkScene", LoanServiceMapLeSceneEnum.LEND_SOLUTION_CHECK_REDUCE.getCode());
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 断直连-风险一审开始执行
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CUT_LINE_LOAN_AUDIT_FIRST, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  cutLineLendAuditFirst(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * 断直连-风险二审通过
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_COMMON_LOAN_AUDIT_SECOND_SUCCESS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void  cutLineLendAuditSecondSuccess(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 断直连-风险二审未通过
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CUT_LINE_LOAN_AUDIT_SECOND_FAIL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void  cutLineLendAuditSecondFail(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 断直连-小贷三审开始执行
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public <T> T  cutLineFocusLendAuditThird(Supplier<T> supplier, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
        return supplier.get();
    }

    /**
     * 断直连-小贷三审通过
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD_SUCCESS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void  cutLineCutLendAuditThirdSuccess(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 断直连-小贷三审失败
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD_FAIL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void  cutLineCutLendAuditThirdFail(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 优惠券核销
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_COUPON_REDEEM, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void couponRedeem(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 优惠券恢复
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_COUPON_RESTORE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void couponRecovery(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 借款提交数据装配
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SUBMIT_DATA_ASSEMBLE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void submitDataAssemble(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial) {
    }

    /**
     * 借款确认风控管制码校验
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_USER_CODES_VALIDATION, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void userCodesValidation(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String scene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("scene", scene);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 后置阻断+补件
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_BIZ_BLOCK_FOR_SUBMIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void bizBlockForLendSubmit(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String result, String scene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("result", result);
        bizData.put("scene", scene);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 借款提交校验
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_SUBMIT_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendSubmitCheck(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String type) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("type", type);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 借款提交校验
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_SUBMIT_CHECK_REJECT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendSubmitCheckReject(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String type) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("type", type);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 借款撮合首复借埋点
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_SCHEME, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendMatchSjs(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String scene, String userflowId) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("scene", scene);
        bizData.put("userflowId", userflowId);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    /**
     * 协议生成埋点
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_PRODUCT_CONTRACT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void productContract(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String bizSerial, String scene) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("scene", scene);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }

    public void addUnStatusBizFlowKey(String bizSerialId) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put(LendEngineServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, bizSerialId);
        FlowTraceContextThreadLocal.addBizData(bizData);
    }
}
