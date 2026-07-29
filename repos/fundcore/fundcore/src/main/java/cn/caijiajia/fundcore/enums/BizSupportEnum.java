package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支持的业务类型
 *
 * @Author wangjingyuan
 * @Date 2019-04-15 09:59
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum BizSupportEnum {

    LPR_QUERY,
    REPAY_PLAN,
    FILE_TRANSFER,
    REGISTER,
    TRY_BIND_CARD,
    CONFIRM_BIND_CARD,
    LEND_TRIAL,
    //放款前
    LEND_PRE,
    LEND,
    LEND_END,
    LEND_QUERY,
    // 放款回调
    LEND_NOTIFY,
    REPAY,
    CREDIT,
    CREDIT_QUERY,
    // 放款过程中的授信回调
    CREDIT_NOTIFY_BY_LEND,
    REPAY_TRIAL,
    SYNC_LOAN,
    WITHDRAW,
    WITHDRAW_QUERY,
    WIPEOUT,
    WIPEOUT_QUERY,
    CREDIT_PORTRAIT,
    DOWN_FILE,
    UNITE_RISK_CONTROL,
    //影像、授信协议、放款协议上传SFTP
    UPLOAD_IMAGES_FILE,
    UPLOAD_CREDIT_FILE,
    UPLOAD_LEND_FILE,
    CREDIT_NOTIFY,
    /**
     * 还款通知
     */
    REPAY_NOTIFY,
    /**
     * 批扣结果回调
     */
    BATCH_DEDUCT_NOTIFY,
    BUY_BACK,
    /**
     * 人行征信通知
     */
    CREDIT_PORTRAIT_NOTIFY,
    /**
     * 提额申请
     */
    PROMOTE_LIMIT,
    /**
     * 人脸检测
     */
    FACE_DETECT,
    /**
     * 用户信息变更
     **/
    ACCOUNT_CHANGE,
    FILE_NOTIFY,
    /**
     * 身份证更新业务
     **/
    ID_CARD_CHANGE_NOTIFY,
    /**
     * 调额调价回调通知
     **/
    LIMIT_CHANGES_NOTIFY,
    /**
     * 调额调价申请
     **/
    CREDIT_LIMIT_ADJUST,
    /**
     * 调额调价申请
     **/
    LIMIT_ADJUST_CALL_BACK,
    /**
     * 授信信息同步
     **/
    CREDITINFO_SYNC,
    /**
     * 结清证明资方通知回调
     **/
    SETTEL_APPLY_NOTIFY,
    /**
     * 绑卡结果回调
     **/
    VERIFY_CARD_NOTIFY,
    //结清证明申请
    SETTLE_CERT_APPLY,
    /**
     * 贷后数据通知
     **/
    COMPENSATORY_NOTIFY,
    /**
     * 合同地址通知
     **/
    CONTRACT_PATH_NOTIFY,
    // 放款审批回调
    LEND_APPROVAL_NOTIFY,

    /**
     * 用户信获取回调
     */
    USER_APPLY_INFO_NOTIFY,

    /**
     * 断直连模式:
     * 断直连提额模式 INCREASE
     * 断直连授信模式 CREIDT
     * 断直连放款模式 LEND
     */
    INCREASE,

    /**
     * 代偿证明申请
     */
    SUBSTITUTE_PROOF_APPLY,

    /**
     * 放款凭证申请
     */
    LEND_VOUCHERS_APPLY,

    /**
     * 统一证明申请
     */
    COMM_CERT_APPLY,

    /**
     * 注销用户
     */
    CANCEL_USER,

    /**
     * 手机号变更
     */
    MOBILE_CHANGE,

    //协议回灌
    CONTRACT_RECHARGE,

    // 权益信息回调
    EQUITY_NOTIFY,

    /**
     * 结清证明上传资方
     */
    CERT_UPLOAD_TO_FUND,

    /**
     * 还款计划通知
     */
    REPAY_PLAN_NOTIFY,

    /**
     * 客服工单创建
     */
    WORK_ORDER_CREATE,
    /**
     * 客服工单进度查询
     */
    WORK_ORDER_QUERY,
    /**
     * 客服工单附件补充
     */
    WORK_ORDER_SUPPLEMENT,
    ;
}
