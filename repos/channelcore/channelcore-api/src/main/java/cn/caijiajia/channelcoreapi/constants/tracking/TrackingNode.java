package cn.caijiajia.channelcoreapi.constants.tracking;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 埋点节点
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum TrackingNode {

    // 撞库
    /**
     * 准入撞库申请
     */
    API_APPLY_ACCESS(TrackingBizCode.ACCESS, "trade_server_access_API", "trade_apiApply_access_API", "准入撞库申请"),
    /**
     * 撞库有效额度校验
     */
    API_APPLY_ACCESS_LIMIT_CHECK(TrackingBizCode.ACCESS, "trade_server_access_limitCheck", "trade_apiApply_access_limitCheck", "撞库有效额度校验"),
    /**
     * 撞库失败重复撞库
     */
    API_APPLY_ACCESS_FAIL_REPEAT(TrackingBizCode.ACCESS, "trade_server_access_failRepeat", "trade_apiApply_access_failRepeat", "撞库失败重复撞库"),
    /**
     * 撞库成功重复撞库
     */
    API_APPLY_ACCESS_SUCCESS_REPEAT(TrackingBizCode.ACCESS, "trade_server_access_successRepeat", "trade_apiApply_access_successRepeat", "撞库成功重复撞库"),
    /**
     * 撞库降级
     */
    API_APPLY_ACCESS_DOWNGRADE(TrackingBizCode.ACCESS, "trade_server_access_downGrade", "trade_apiApply_access_downGrade", "撞库降级"),
    /**
     * 撞库MD5解码
     */
    API_APPLY_ACCESS_MD5DECODE(TrackingBizCode.ACCESS, "trade_server_access_md5Decode", "trade_apiApply_access_md5Decode", "撞库MD5解码"),
    /**
     * 撞库风险校验
     */
    API_APPLY_ACCESS_RISK_CHECK(TrackingBizCode.ACCESS, "trade_server_access_riskCheck", "trade_apiApply_access_riskCheck", "撞库风险校验"),
    /**
     * 撞库风险数据加工
     */
    API_APPLY_ACCESS_RISK_DATA(TrackingBizCode.ACCESS, "trade_server_access_riskData", "trade_apiApply_access_riskData", "撞库风险数据加工"),
    // 进件
    /**
     * 进件申请
     */
    API_APPLY_APPLY(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_API", "trade_apiApply_apply_API", "进件申请"),
    /**
     * 进件资料检查
     */
    API_APPLY_APPLY_CHECK(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_check", "trade_apiApply_apply_check", "进件资料检查"),
    /**
     * 进件撞库申请
     */
    API_APPLY_APPLY_ACCESS(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_access", "trade_apiApply_apply_access", "进件撞库申请"),
    /**
     * 用户注册
     */
    API_APPLY_APPLY_REGISTER(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_register", "trade_apiApply_apply_register", "用户注册"),
    /**
     * LBS转换
     */
    API_APPLY_APPLY_LBS(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_LBS", "trade_apiApply_apply_LBS", "LBS转换"),
    /**
     * 影像件上传
     */
    API_APPLY_APPLY_IMAGE(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_image", "trade_apiApply_apply_image", "影像件上传"),
    /**
     * 提交AC
     */
    API_APPLY_APPLY_SUBMIT(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_submit", "trade_apiApply_apply_submit", "提交AC"),
    /**
     * 进件结果查询
     */
    API_APPLY_APPLY_RESULT(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_result", "trade_apiApply_apply_result", "进件结果查询"),
    /**
     * 进件结果推送
     */
    API_APPLY_APPLY_NOTIFY(TrackingBizCode.CREDIT_APPLY, "trade_server_apply_notify", "trade_apiApply_apply_notify", "进件结果推送"),
    // 借款前置检查
    /**
     * 借款前置检查
     */
    API_LEND_FRONT_CHECK(TrackingBizCode.LEND_CHECK, "trade_server_front_check", "trade_apiLend_front_check", "借款前置检查"),
    // 借款试算
    /**
     * 借款试算申请
     */
    API_LEND_TRIAL(TrackingBizCode.LEND_TRIAL, "trade_server_trial", "trade_apiLend_trial", "借款试算申请"),
    /**
     * 借款试算校验
     */
    API_LEND_TRIAL_CHECK(TrackingBizCode.LEND_TRIAL, "trade_server_trial_check", "trade_apiLend_trial_check", "借款试算校验"),
    /**
     * 借款试算路由
     */
    API_LEND_TRIAL_ROUTE(TrackingBizCode.LEND_TRIAL, "trade_server_trial_route", "trade_apiLend_trial_route", "借款试算路由"),
    /**
     * 借款试算提交
     */
    API_LEND_TRIAL_SUBMIT(TrackingBizCode.LEND_TRIAL, "trade_server_trial_submit", "trade_apiLend_trial_submit", "借款试算提交"),
    // 绑卡
    /**
     * 绑卡申请
     */
    API_LEND_CARD(TrackingBizCode.BIND_CARD, "trade_server_card", "trade_apiCard_card", "绑卡申请"),
    /**
     * 绑卡发码间隔检查
     */
    API_LEND_CARD_BIND_INTERVAL_CHECK(TrackingBizCode.BIND_CARD, "trade_server_card_bind_interval_check", "trade_apiCard_bind_interval_check", "绑卡发码间隔检查"),
    /**
     * 绑卡发码重复检查
     */
    API_LEND_CARD_BIND_REPEAT_CHECK(TrackingBizCode.BIND_CARD, "trade_server_card_bind_repeat_check", "trade_apiCard_bind_repeat_check", "绑卡发码重复检查"),
    /**
     * 绑卡发码
     */
    API_LEND_CARD_BIND(TrackingBizCode.BIND_CARD, "trade_server_card_bind", "trade_apiCard_bind", "绑卡发码"),
    /**
     * 绑卡验码
     */
    API_LEND_CARD_SIGN(TrackingBizCode.BIND_CARD, "trade_server_card_sign", "trade_apiCard_sign", "绑卡验码"),
    // 借款
    /**
     * 借款申请
     */
    API_LEND_LEND_APPLY(TrackingBizCode.LEND, "trade_server_lend_apply", "trade_apiLend_lend_apply", "借款申请"),
    /**
     * 借款校验
     */
    API_LEND_LEND_CHECK(TrackingBizCode.LEND, "trade_server_lend_check", "trade_apiLend_lend_check", "借款校验"),
    /**
     * 借款路由
     */
    API_LEND_LEND_ROUTE(TrackingBizCode.LEND, "trade_server_lend_route", "trade_apiLend_lend_route", "借款路由"),
    /**
     * 借款二次绑卡-协议号共享
     */
    API_LEND_LEND_CARD_BIND_SYNC(TrackingBizCode.LEND, "trade_server_lend_card_bind_sync", "trade_apiLend_lend_card_bind_sync", "借款二次绑卡-协议号共享"),
    /**
     * 借款二次绑卡-是否需要二次绑卡校验
     */
    API_LEND_LEND_CARD_BIND_CHECK(TrackingBizCode.LEND, "trade_server_lend_card_bind_check", "trade_apiLend_lend_card_bind_check", "借款二次绑卡-是否需要二次绑卡校验"),
    /**
     * 借款二次绑卡-发码
     */
    API_LEND_LEND_CARD_BIND(TrackingBizCode.LEND, "trade_server_lend_card_bind", "trade_apiLend_lend_card_bind", "借款二次绑卡-发码"),
    /**
     * 借款二次绑卡-验码
     */
    API_LEND_LEND_CARD_SIGN(TrackingBizCode.LEND, "trade_server_lend_card_sign", "trade_apiLend_lend_card_sign", "借款二次绑卡-验码"),
    /**
     * 贷中补件-LBS转换
     */
    API_LEND_LEND_LBS(TrackingBizCode.LEND, "trade_server_lend_lbs", "trade_apiLend_lend_lbs", "贷中补件-LBS转换"),
    /**
     * 贷中补件-影像件下载
     */
    API_LEND_LEND_IMAGE(TrackingBizCode.LEND, "trade_server_lend_image", "trade_apiLend_lend_image", "贷中补件-影像件下载"),
    /**
     * 贷中补件-OCR识别
     */
    API_LEND_LEND_OCR(TrackingBizCode.LEND, "trade_server_lend_ocr", "trade_apiLend_lend_ocr", "贷中补件-OCR识别"),
    /**
     * 贷中补件-补件发起
     */
    API_LEND_LEND_SUPPLEMENT(TrackingBizCode.LEND, "trade_server_lend_supplement", "trade_apiLend_lend_supplement", "贷中补件-补件发起"),
    /**
     * 借款提交
     */
    API_LEND_LEND_SUBMIT(TrackingBizCode.LEND, "trade_server_lend_submit", "trade_apiLend_lend_submit", "借款提交"),
    /**
     * 借款结果查询
     */
    API_LEND_LEND_RESULT(TrackingBizCode.LEND, "trade_server_lend_result", "trade_apiLend_lend_result", "借款结果查询"),
    /**
     * 借款结果回调
     */
    API_LEND_LEND_NOTIFY(TrackingBizCode.LEND, "trade_server_lend_notify", "trade_apiLend_lend_notify", "借款结果回调"),
    // 还款试算
    /**
     * 还款试算申请
     */
    API_REPAY_TRIAL_API(TrackingBizCode.REPAY_TRIAL, "trade_server_trial_API", "trade_apiRepay_trial_API", "还款试算申请"),
    /**
     * 还款试算渠道前置校验
     */
    API_REPAY_TRIAL_API_CHECK(TrackingBizCode.REPAY_TRIAL, "trade_server_trial_apiCheck", "trade_apiRepay_trial_apiCheck", "还款试算渠道前置校验"),
    /**
     * 还款试算账务前置校验
     */
    API_REPAY_TRIAL_REPAY_FRONT_CHECK(TrackingBizCode.REPAY_TRIAL, "trade_server_trial_repayfrontCheck", "trade_apiRepay_trial_repayfrontCheck", "还款试算账务前置校验"),
    /**
     * 还款试算
     */
    API_REPAY_TRIAL_TRIAL(TrackingBizCode.REPAY_TRIAL, "trade_server_trial_trial", "trade_apiRepay_trial_trial", "还款试算"),
    // 还款
    /**
     * 还款申请
     */
    API_REPAY_SUBMIT_API(TrackingBizCode.REPAY, "trade_server_repay_apply", "trade_apiRepay_apply", "还款申请"),
    /**
     * 还款申请渠道前置校验
     */
    API_REPAY_SUBMIT_API_CHECK(TrackingBizCode.REPAY, "trade_server_repay_apiCheck", "trade_apiRepay_apiCheck", "还款申请渠道前置校验"),
    /**
     * 还款申请账务前置校验
     */
    API_REPAY_SUBMIT_REPAY_FRONT_CHECK(TrackingBizCode.REPAY, "trade_server_repay_repayfrontCheck", "trade_apiRepay_repayfrontCheck", "还款申请账务前置校验"),
    /**
     * 还款二次绑卡-协议号共享
     */
    API_REPAY_CARD_BIND_SYNC(TrackingBizCode.REPAY, "trade_server_repay_card_bind_sync", "trade_apiRepay_card_bind_sync", "还款二次绑卡-协议号共享"),
    /**
     * 还款二次绑卡-是否需要二次绑卡校验
     */
    API_REPAY_CARD_BIND_CHECK(TrackingBizCode.REPAY, "trade_server_repay_card_bind_check", "trade_apiRepay_card_bind_check", "还款二次绑卡-是否需要二次绑卡校验"),
    /**
     * 还款二次绑卡-发码
     */
    API_REPAY_SUBMIT_CARD_BIND(TrackingBizCode.REPAY, "trade_server_repay_card_bind", "trade_apiRepay_card_bind", "还款二次绑卡-发码"),
    /**
     * 还款二次绑卡-验码
     */
    API_REPAY_SUBMIT_CARD_SIGN(TrackingBizCode.REPAY, "trade_server_repay_card_sign", "trade_apiRepay_card_sign", "还款二次绑卡-验码"),
    /**
     * 还款试算
     */
    API_REPAY_SUBMIT_TRIAL(TrackingBizCode.REPAY, "trade_server_repay_trial", "trade_apiRepay_trial", "还款试算"),
    /**
     * 还款提交
     */
    API_REPAY_SUBMIT(TrackingBizCode.REPAY, "trade_server_repay_submit", "trade_apiRepay_submit", "还款提交"),
    /**
     * 还款结果查询
     */
    API_REPAY_RESULT(TrackingBizCode.REPAY, "trade_server_repay_result", "trade_apiRepay_result", "还款结果查询"),
    /**
     * 还款结果回调
     */
    API_REPAY_NOTIFY(TrackingBizCode.REPAY, "trade_server_repay_notify", "trade_apiRepay_notify", "还款结果回调"),
    ;

    /**
     * 埋点业务场景
     */
    private final TrackingBizCode bizCode;
    /**
     * 事件编码
     */
    private final String eventCode;
    /**
     * 业务流程中节点定义编码
     */
    private final String bizActionCode;
    /**
     * 描述
     */
    private final String desc;

}