package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务枚举类
 *
 * @Author wangjingyuan
 * @Date 2019-05-07 15:08
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum TransCodeEnum {

    /**
     * 枚举详情
     */
    CUST_INDIVID_QUERY("网贷信息查询", "custIndividQuery"),
    CUST_INFO_ADD("客户信息新增", "custInfoAdd"),
    CUST_INFO_SUPPLY("客户信息补录", "custInfoSupply"),
    CUST_IMAGE_UPLOAD("客户影像上传", "custImageUpload"),
    CUST_FACE_IMAGE_UPLOAD("客户人脸上传", "custFaceImageUpload"),
    CREDIT_LIMIT_ACTIVE("额度激活", "creditLimitActive"),
    PRE_LEND_APPLY("放款支用申请", "preLendApply"),
    PRE_LEND_QUERY("放款支用结果查询", "preLendQuery"),
    LEND_GARENTEE_APPLY("放款支用担保申请", "lendGarenteeApply"),
    CONTRACT_SIGN("合同签订", "contractSign"),
    LEND_CONTRACT_SIGN("借款合同签订", "lendContractSign"),
    LEND_CONTRACT_SIGN_QRY("借款合同签订结果查询", "lendContractSignQry"),
    LEND_CONTRACT_DOWNLOAD("借款合同下载", "lendContractDownLoad"),
    LEND_RETURN_APPLY("借款失败回退红冲通知", "lendReturnApply"),
    LEND_APPLY_CANCEL("借款申请作废通知", "lendApplyCancel"),
    LEND_RESULT_NOTIFY("借款结果通知", "lendResultNotify"),
    REPAY_RESULT_NOTIFY("还款结果通知", "repayResultNotify"),
    REPAY_PLAN_NOTIFY("还款计划通知", "repayPlanNotify"),

    CONTRACT_APPLY("合同申请", "contractApply"),
    CONTRACT_QUERY("合同查询", "contractQuery"),

    TRY_BIND_CARD("绑卡申请", "tryBindCard"),
    NEED_TRY_BIND_CARD("是否需要绑卡申请", "needTryBindCard"),
    OBTAIN_TOKEN("获取TOKEN", "obtainToken"),
    UNITE_RISK_CHECK_APPLY("联合风控申请", "uniteRiskCheckApply"),
    CONFIRM_BIND_CARD("绑卡提交", "confirmBindCard"),
    BIND_CARD_QUERY("绑卡结果查询", "bindCardQuery"),
    H5_BIND_CARD_VIEW("H5绑卡跳转链接", "h5BindCardView"),
    UPLOAD_FILE("上传文件", "uploadFile"),
    USER_REGISTER("用户注册", "userRegister"),
    FACE_INFO_FOR_CODE("刷脸信息获取code", "faceInfoForCode"),
    GET_OPENID("获取openId", "getOpenId"),
    USER_REGISTER_QUERY("用户注册查询", "userRegisterQuery"),
    USER_REGISTER_CHECK("用户核身", "userRegisterCheck"),
    ADD_EMERGENCY_CONTACT("添加紧急联系人", "addEmergencyContact"),
    PRE_ACCOUNT("绑卡提交", "preAccount"),
    OPEN_ACCT("开户", "openAcct"),
    TRUST_PLAN("信托计划", "trustPlan"),
    LEND_TRIAL("借款试算", "lendTrial"),
    CREDIT_ACCESS("授信许可", "creditAccess"),
    PRE_CREDIT("授信前风控", "creditApply"),
    PRE_CREDIT_QUERY("授信前风控查询", "creditQuery"),
    CREDIT_APPLY("授信申请", "creditApply"),
    CREDIT_APPLY_NOTICE("授信通知", "creditApplyNotice"),
    CREDIT_QUERY("授信结果查询", "creditQuery"),
    CREDIT_LIMIT_QUERY("授信额度查询", "creditLimitQuery"),
    CREDIT_LIMIT_ADJUST("调额调价", "creditLimitAdjust"),
    CREDIT_LIMIT_ADJUST_QUERY("调额调价结果查询", "creditLimitAdjustQuery"),
    QUOTA_HANDLE("额度支用", "quotaHandle"),
    LEND_QUERY("放款结果查询", "lendQuery"),
    WIPE_OUT("抹账申请", "WIPE_OUT"),
    WIPE_OUT_QUERY("抹账查询", "WIPE_OUT_QUERY"),
    WITHDRAW_QUERY("提现查询", "WITHDRAW_QUERY"),
    INSURANCE_POLICY_NM("保单号同步", "insurancePolicyNm"),
    REPAY_PLAN_QUERY("还款计划查询", "repayPlanQuery"),
    UPLOAD_DATA("上传资料", "uploadData"),
    CONTRACT_NOTIFY("合同通知", "CONTRACT_NOTIFY"),
    CONTRACT_NOTIFY_QUERY("合同通知查询", "CONTRACT_NOTIFY_QUERY"),
    REPAY_TRIAL("还款试算", "repayTrial"),
    REPAY_TRIAL_V2("还款试算v2", "repayTrialV2"),
    REPAY_NOTIFY("还款通知", "repayNotify"),
    REPAY_ALL("提前结清", "repayAll"),
    REPAY("还款", "repay"),
    OFFLINE_REPAY("线下还款", "offlineRepay"),
    REPAY_QUERY("还款结果查询", "repayQuery"),
    PAYMENT_QUERY("还款分账明细", "paymentQuery"),
    UPLOAD_OCR_INFO("上传身份证及活体照片", "uploadOcrInfo"),
    OBTAIN_CONTRACT_ELEMENTS("获取合同要素", "obtainContractElements"),
    OBTAIN_CONTRACT_FILEID("获取合同的文件id", "obtainContractId"),
    CONTRACT_DOWN("合同下载", "contractDown"),
    FILE_DOWNLOAD_GW("文件下载", "fileDownloadGw"),
    PRE_REPAY_APPLY("还款前置申请", "preRepayApply"),
    REPAY_APPLY("还款申请", "repayApply"),
    REPAY_SYNC("还款数据推送", "repaySync"),
    REPAY_SYNC_QUERY("还款数据推送结果查询", "repaySyncQuery"),
    CUSTOMER_INFO_MAINTAIN("客户信息维护", "customerInfoMaintain"),
    LIMIT_QUERY("额度查询", "limitQuery"),
    FILE_NOTICE("文件通知", "FILE_NOTICE"),
    CHANGE_BIND_CARD("换绑申请", "changeBindCard"),
    REPAY_PLAN_SYNC("还款计划推送至资方", "repayPlanSync"),
    REPAY_PLAN_SYNC_QUERY("还款计划推送至资方结果查询", "repayPlanSyncQuery"),
    QUERY_LPR("lpr费率查询", "queryLpr"),
    FILE_QUERY("文件查询", "fileQuery"),
    UNITE_RISK_CONTROL("联合风控查询", "uniteRiskControl"),
    BUYBACK_APPLY("回购申请", "buybackApply"),
    BUYBACK_QUERY("回购查询", "buybackQuery"),
    CREDIT_SUPPLE("授信补充", "creditSupple"),
    LEND_SUPPLE("借款前补充资料", "lendSupple"),
    UPDATE_REPAY_CARD("更新还款卡信息", "updateRepayCard"),
    PROMOTE_APPLY("提额申请", "promoteApply"),
    PROMOTE_QUERY("提额结果查询", "promoteQuery"),
    FACE_DETECT_QUERY("人脸验证查询", "faceDetectQuery"),
    LEND_PUSH_LIVE_PHOTO("借款前活体资料推送", "lendPushLivePhoto"),
    OFFLINE_LEND_BY_FUND("还呗授信，资方app放款", "offlineLendByFund"),
    LEND_APPLY_FIRST("首借", "lendApplyFirst"),
    LEND_APPLY_AGAIN("复借", "lendApplyAgain"),

    INSURE_INFO("放款前投保", "insureInfo"),
    FUND_QUERY("放款资方查询", "fundQuery"),
    PROTOCOL_TEMP("资方合同模板", "protocolTemp"),
    CONTRACT_URL("资方合同地址", "contranctUrl"),
    SUPPLE_AUTH("补件认证", "suppleAuth"),
    SUPPLE_AUTH_QUERY("资方合同地址", "suppleAuthQuery"),
    QUERY_CONTRACT_URL("查询借钱预匹配协议url", "queryContractUrl"),

    CREATE_FUND_LEND_ORDER("创建资方借钱订单", "createFundLendOrder"),
    QUERY_FUND_LEND_ORDER("查询资方借钱订单信息", "queryFundLendOrder"),
    CONFIRM_REPAY_DEDUCTION("确认还款划扣", "confirmRepayDeduction"),
    QUERY_POST_LEND_CONTRACT_URL("放款后查询用户签署的资金协议", "queryPostLendContractUrl"),
    SINGLE_REPAY_TRIAL("单期还款试算", "singleRepayTrial"),
    SINGLE_REPAY_APPLY("单期还款申请", "singleRepayApply"),
    OVER_REPAY_TRIAL("逾期还款试算", "overRepayTrial"),

    CONTRACT_NO_SYNC("签约号同步", "contractNoSync"),
    CONTRACT_NO_SYNC_QUERY("签约号同步结果查询", "contractNoSyncQuery"),
    SETTLE_CERT_NOTIFY_FUND("通知资方准备结清证明", "settleCertNotifyFund"),
    SETTLE_CERT_QUERY_FUND("查询资方结清证明", "settleCertQueryFund"),
    REPAY_NEED_SEND_SMS("还款是否需要发送验证码", "repayNeedSendSms"),
    PRE_LEND_CHECK("提款前检查", "preLendCheck"),
    ID_CARD_CHANGE_NOTIFY("证件变更通知", "idCardChangeNotify"),
    ID_CARD_CHANGE_QUERY("证件变更结果查询", "idCardChangeQuery"),
    LEND_PARAM_QUERY("借款参数查询", "lendParamQuery"),

    CUSTOMER_INFO_UPDATE_NOTIFY("客户信息更新通知", "customerInfoUpdateNotify"),
    SIGN_STATUS_QUERY("银行卡签约状态查询", "signStatusQuery"),
    REPAY_CHARGE("还款入账", "repayCharge"),
    REPAY_CHARGE_QUERY("还款入账查询", "repayChargeQuery"),
    PAYMENT_NOTIFY("支付信息通知", "paymentNotify"),

    BACK_TRACKING_QUERY("补录查询", "backTrackingQuery"),
    BACK_TRACKING_APPLY("补录申请", "backTrackingApply"),
    SUPPORT_CARD_QUERY("支持银行卡查询", "supportCardQuery"),

    SUPPORT_BANKLIST_QUERY("银行卡支持列表查询", "supportBankListQuery"),
    BOUND_CARDLIST_QUERY("已绑定银行卡列表查询", "boundCardlistQuery"),
    ACCOUNT_BIND("账户关系绑定", "accountBind"),
    SUBMIT_AND_CHECK("授信数据提交复合", "submitAndCheck"),
    QUERY_AGREEMENT("协议查询", "queryAgreement"),
    QUERY_REAL_ACCOUNT("查询实时账户", "queryRealAccount"),
    REFUND("退单", "refund"),
    REPAY_CONFIRM("还款确认", "repayConfirm"),
    DEDUCT_REPAY("批扣还款申请", "deductRepay"),
    DEDUCT_REPAY_QUERY("批扣还款查询", "deductRepayQuery"),
    LEND_APPROVE_APPLY("放款审批申请", "lendApproveApply"),
    LEND_APPROVE_QUERY("放款审批查询", "lendApproveQuery"),
    LEND_NEED_SEND_SMS("借款是否需要发送验证码", "lendNeedSendSms"),
    COMPENSATORY_NOTIFY("贷后数据通知", "compensatoryNotify"),
    COMPENSATORY_APPLY("代偿还款申请", "compensatoryApply"),
    CREDIT_CANCEL_APPLY("授信撤销申请", "creditCancelApply"),
    CREDIT_CANCEL_QUERY("授信撤销查询", "creditCancelQuery"),
    LEND_CANCEL_APPLY("放款撤销申请", "lendCancelApply"),
    LEND_CANCEL_QUERY("放款撤销查询", "lendCancelQuery"),
    CONTRACT_RECHARGE("协议签章", "contractRecharge"),
    INCOME_NOTIFY("还款入账通知", "incomeNotify"),
    INCOME_NOTIFY_QUERY("还款入账通知查询", "incomeNotifyQuery"),
    LEND_VOUCHERS_APPLY("放款凭证申请", "lendVouchersApply"),
    SUBSTITUTE_PROOF_APPLY("代偿证明申请", "SubstituteProofApply"),
    SETTLE_CERT_APPLY("结清证明申请", "SettleProofApply"),
    LEND_VOUCHERS_QUERY("放款凭证申请","lendVouchersQuery"),
    SUBSTITUTE_PROOF_QUERY("代偿证明申请","SubstituteProofQuery"),
    SETTLE_CERT_QUERY("结清证明申请","SettleProofQuery"),
    COMM_CERT_APPLY("统一证明申请", "CommProofApply"),
    PROOF_SEARCH_QUERY("证明查询", "ProofSearchQuery"),
    PROOF_DOWNLOAD_APPLY("证明下载", "ProofDownloadApply"),
    PAY_RECON_FILE_APPLY("扣款明细文件申请", "PayReconFileApply"),
    PAY_RECON_FILE_DOWNLOAD("扣款明细文件下载", "PayReconFileDownload"),
    ACCOUNT_FILE_DOWNLOAD("对账文件下载", "accountFileDownload"),

    CREDIT_PORTRAIT_APPLY("联合建模准入申请","CreditPortraitApply"),
    CREDIT_PORTRAIT_QUERY("联合建模准入查询","CreditPortraitQuery"),

    CREDIT_QUALIFICATION("授信预审查询","CreditQualification"),


    /**
     * 适用于 换呗扣款转资方扣款的资方，便于配置,便于灰度
     */
    REPAY_FUND_APPLY("还款申请", "repayApply"),
    REPAY_FUND_QUERY("还款查询", "repayApply"),
    //适用于南京银行还款前调用资方扣款指令
    DEDUCTION_APPLY("扣款指令申请", "deductionApply"),

    /**
     * 适用于多个合同通知接口
     */
    CONTRACT_NOTIFY_NEW("合同通知", "CONTRACT_NOTIFY_NEW"),
    CONTRACT_NOTIFY_QUERY_NEW("合同通知查询", "CONTRACT_NOTIFY_QUERY_NEW"),

    DERATE_SYNC("减免信息同步", "derateSync"),
    DERATE_SYNC_QUERY("减免信息同步结果查询", "derateSyncQuery"),

    CANCEL_USER("用户注销", "CANCEL_USER"),

    MOBILE_CHANGE("手机号变更", "MOBILE_CHANGE"),
    CHANGE_INFO("非证件信息变更", "CHANGE_INFO"),
    TRUST_DEBT_BALANCE("信托债转余额查询", "TRUST_DEBT_BALANCE"),

    JOINT_LOAN_LEND_APPLY("联合贷放款申请", "JOINT_LOAN_LEND_APPLY"),
    JOINT_LOAN_LEND_QUERY("联合贷放款查询", "JOINT_LOAN_LEND_QUERY"),

    JOINT_LOAN_CREDIT_APPLY("联合贷授信申请", "JOINT_LOAN_CREDIT_APPLY"),
    JOINT_LOAN_CREDIT_QUERY("联合贷授信查询", "JOINT_LOAN_CREDIT_QUERY"),

    JOINT_LOAN_REPAY_APPLY("联合贷还款申请", "JOINT_LOAN_REPAY_APPLY"),
    JOINT_LOAN_REPAY_QUERY("联合贷还款查询", "JOINT_LOAN_REPAY_QUERY"),
    JOINT_LOAN_COMM_CERT_APPLY("联合贷资方凭证申请", "JOINT_LOAN_COMM_CERT_APPLY"),
    JOINT_LOAN_COMM_CERT_QUERY("联合贷资方凭证查询", "JOINT_LOAN_COMM_CERT_QUERY"),

    EQUITY_QUERY("权益订单信息查询","EQUITY_QUERY"),

    FUND_LOAN_NOTIFY("放款借据通知资方", "FUND_LOAN_NOTIFY"),
    FUND_LOAN_NOTIFY_QUERY("放款借据通知资方后查询", "FUND_LOAN_NOTIFY_QUERY"),

    WORK_ORDER_HANDLE_RESULT("客服工单处理结果通知", "WORK_ORDER_HANDLE_RESULT"),
    WORK_ORDER_FILE_UPLOAD("客服工单处理附件上传", "WORK_ORDER_FILE_UPLOAD"),
    WORK_ORDER_FILE_DOWNLOAD("客服工单处理附下载", "WORK_ORDER_FILE_DOWNLOAD"),

    CONFIRM_PAGE_QUERY("获取确认页地址", "CONFIRM_PAGE_QUERY"),
    ;

    /**
     * 业务名称
     */
    private String bizName;

    /**
     * 提数模板
     */
    private String obtainDataTemp;

}
