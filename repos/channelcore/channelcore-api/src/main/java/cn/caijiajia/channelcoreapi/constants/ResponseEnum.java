package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.Arrays;

/**
 * <pre>
 * 异常码
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public enum ResponseEnum {

    /**
     * 通用
     */
    SUCCESS(200, "成功", HttpStatus.OK),
    PARAM_ERROR(400, "参数异常", HttpStatus.BAD_REQUEST),
    SYS_ERROR(500, "系统异常", HttpStatus.INTERNAL_SERVER_ERROR),
    MESSAGE_BODY_EMPTY(500, "请求体为空", HttpStatus.INTERNAL_SERVER_ERROR),
    BASE_REQ_EMPTY(500, "请求为空", HttpStatus.INTERNAL_SERVER_ERROR),
    METHOD_ERROR(500, "请求方法错误", HttpStatus.INTERNAL_SERVER_ERROR),
    CHANNEL_ERROR(500, "请求渠道错误", HttpStatus.INTERNAL_SERVER_ERROR),
    CALL_EXTERNAL_ERROR(900, "调用外部系统异常", HttpStatus.INTERNAL_SERVER_ERROR),
    CALL_REPOSITORY_ERROR(910, "调用存储层异常", HttpStatus.INTERNAL_SERVER_ERROR),
    CHANNEL_CONFIG_NULL(930, "渠道配置为空", HttpStatus.INTERNAL_SERVER_ERROR),
    MIGRATE_USER_ERROR(940, "用户迁移失败", HttpStatus.INTERNAL_SERVER_ERROR),
    NOTIFY_ERROR(500, "推送渠道失败", HttpStatus.INTERNAL_SERVER_ERROR),

    DECRYPT_ERROR(500, "参数解密异常", HttpStatus.INTERNAL_SERVER_ERROR),
    ENCRYPT_ERROR(500, "参数加密异常", HttpStatus.INTERNAL_SERVER_ERROR),
    /**
     * 撞库
     */
    ACCESS_SUCCESS(200, "撞库通过", HttpStatus.OK),
    ACCESS_DEGRADATION(1000, "撞库降级", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCESS_REPEAT(1001, "重复撞库", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCESS_MD5_CHECK_REJECT(1002, "撞库MD5未通过", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCESS_RISK_CHECK_REJECT(1003, "撞库风险拒绝", HttpStatus.INTERNAL_SERVER_ERROR),
    NOT_SUPPORT_ACCESS_FACTOR(1004, "不支持的撞库要素", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 授信
     */
    USER_NO_CREDIT(2001, "用户未授信", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_RECORD_EXIST(2002, "授信记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_DATA_NOT_PASS(2003, "进件资料审核不通过", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_REPEAT(2004, "重复进件", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCESS_RISK_REJECT(2005, "进件准入拒绝", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_SUBMIT_ERROR(2006, "进件提交失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_IMAGE_DATA_ERROR(2007, "进件影像件下载失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_RESULT_QUERY_ERROR(2008, "进件结果查询失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_NOTIFY_ERROR(2009, "进件推送渠道失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_ACCEPT_RISK_ACCOUNT_ERROR(2010, "进件成功开户失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_IDNO_CARD_OCR_FRONT_ERROR(2011, "进件身份证正面识别失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_IDNO_CARD_OCR_BACK_ERROR(2012, "进件身份证背面识别失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_IDNO_CARD_ERROR(2013, "进件身份证号校验不一致", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_APPLY_AUDITING_DENIED(2014, "进件审核拒绝", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 绑卡
     */
    BIND_CARD_SMS_TOO_FREQUENTLY(3001, "绑卡短信发送太频繁,请稍后再试", HttpStatus.INTERNAL_SERVER_ERROR),
    CARD_HAS_SIGNED(3002, "卡已签约", HttpStatus.INTERNAL_SERVER_ERROR),
    BIND_CARD_SMS_SEND_ERROR(3003, "绑卡发送验证码失败", HttpStatus.INTERNAL_SERVER_ERROR),
    BIND_CARD_RECORD_NOT_EXIST(3004, "绑卡记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    BIND_CARD_SMS_CHECK_ERROR(3005, "短信验证失败", HttpStatus.INTERNAL_SERVER_ERROR),
    SET_DEFAULT_CARD_ERROR(3006, "设置默认卡失败", HttpStatus.INTERNAL_SERVER_ERROR),
    DELETE_BIND_CARD_ERROR(3007, "解绑卡失败", HttpStatus.INTERNAL_SERVER_ERROR),
    SYNC_BIND_CARD_ERROR(3008, "同步绑卡失败", HttpStatus.INTERNAL_SERVER_ERROR),
    BIND_CARD_SCENE_ERROR(3009, "绑卡场景不正确", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 借款
     */
    LEND_AMT_CHECK_ERROR(4001, "不支持的借款金额", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_STAGE_CHECK_ERROR(4002, "不支持的借款期数", HttpStatus.INTERNAL_SERVER_ERROR),
    EXIST_LENDING_ORDER(4003, "存在放款中订单", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_ROUTE_ERROR(4004, "借款路由失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_SMS_SEND_ERROR(4005, "借款验证码发送失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_NEED_SMS_CHECK(4006, "借款需要增验短信", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_SMS_CHECK_ERROR(4007, "借款短信验证不通过", HttpStatus.INTERNAL_SERVER_ERROR),
    SET_LEND_DEFAULT_CARD_ERROR(4008, "设置借款默认卡失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TRIAL_ERROR(4009, "借款试算失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TRIAL_CHECK_ERROR(4010, "借款试算校验失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TRIAL_ROUTE_ERROR(4011, "借款试算路由失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_CHECK_ERROR(4012, "借款校验失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_RECORD_NOT_EXIST(4013, "借款记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_SUBMIT_FAIL(4014, "借款提交失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_LOANED_FAIL(4015,"放款成功入账失败",HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_MODE_NOT_SUPPORT(4016,"借款模式不支持",HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 还款
     */
    REPAY_PLAN_NOT_EXIST(5001, "还款计划不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_CHECK_NOT_PASS(5002, "还款前置校验不通过", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_SMS_SEND_ERROR(5003, "还款验证码发送失败", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_NEED_SMS_CHECK(5004, "还款需要增验短信", HttpStatus.INTERNAL_SERVER_ERROR),
    SET_REPAY_DEFAULT_CARD_ERROR(5005, "设置还款默认卡失败", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_TRIAL_ERROR(5006, "还款试算失败", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_SUBMIT_ERROR(5007, "还款提交失败", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_RECORD_NOT_EXIST(5008, "还款记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_SMS_CHECK_ERROR(5009, "还款短信验证不通过", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_DETAIL_NOT_EXIST(5010, "还款明细不存在", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 用户
     */
    USER_STATUS_CHECK_ERROR(6001, "用户状态异常", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_HAS_OVERDUE(6002, "用户逾期", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_CREDIT_STATUS_CHECK_ERROR(6003, "授信状态异常", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_MAPPING_ERROR(6004, "用户映射不匹配", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_NOT_EXIST(6005, "用户不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_REGISTER_ERROR(6006, "用户注册失败", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_MOBILE_REGISTER_TIME_OVER_LIMIT(6007, "手机号注册次数超限", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_REAL_NAME_ERROR(6008, "用户实名认证异常", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_CHANGE_MOBILE_ERROR(6009, "用户修改手机号异常", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_REAL_NAME_AUDITING(6010, "用户实名认证审核中", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_CLOSE_CHECK_FAIL(6011, "账户关闭校验失败", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_CLOSE_ERROR(6012, "账户关闭校异常", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 账户
     */
    CREDIT_ACCOUNT_FROZEN(7001, "账户被冻结", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_BLOCKED(7002, "账户被管制", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_LIMIT_NOT_ENOUGH(7003, "账户可用额度不足", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_HAS_OVERDUE(7004, "账户逾期", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_PRICING_NULL(7005, "账户定价为空", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED(7006, "账户额度恢复失败", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_LIMIT_ADJUST_NULL(7007, "账户额度调整记录为空", HttpStatus.INTERNAL_SERVER_ERROR),
    CREDIT_ACCOUNT_LIMIT_ADJUST_FAILED(7008, "账户额度调整失败", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 订单
     */
    EXIST_OVERDUE_LOAN(8001, "存在逾期订单", HttpStatus.INTERNAL_SERVER_ERROR),
    EXIST_LENDING_LOAN(8002, "存在放款中订单", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 协议
     */
    CONTRACT_AUTH_ERROR(9001, "协议验签不通过", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 文件
     */
    FILE_FILE_TOO_LARGE(11001,"文件过大", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_PARAM_ERROR(11002,"文件参数非法", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_RECORD_NOT_EXIST(11003,"借款记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_CONTRACT_RECORD_NOT_EXIST(11004,"协议记录关联不到交易数据", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_NOT_DATA(11005,"无数据可执行", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_FILE_NOT_EXIST(11006,"文件网关返回文件不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_TERM_NOT_EXIST(11007,"当日分期记录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_LEND_AMOUNT_ERROR(11008,"借款金额不匹配", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_COMPENSATE_TERM_NOT_EXIST(11009,"找不到回购对应的期数", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_REPAY_AMOUNT_ERROR(11010,"还款金额不匹配", HttpStatus.INTERNAL_SERVER_ERROR),

    ID_CARD_OCR_FAIL(10001, "ocr识别失败",  HttpStatus.INTERNAL_SERVER_ERROR),
    ID_CARD_OCR_CHECK_FAIL(10002, "ocr识别信息校验失败",  HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 结清证明
     */
    SETTLE_CERT_APPLY_ERROR(12001, "结清证明申请失败", HttpStatus.INTERNAL_SERVER_ERROR),
    SETTLE_CERT_APPLY_NOT_EXIST(12002, "结清证明申请纪录不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    SETTLE_CERT_QUERY_ERROR(12003, "结清证明查询失败", HttpStatus.INTERNAL_SERVER_ERROR),
    SETTLE_CERT_TRANSFER_ERROR(12004, "结清证明传输失败", HttpStatus.INTERNAL_SERVER_ERROR),

    ;
    private final int code;

    private final String msg;

    private final HttpStatus httpStatus;

    private ResponseEnum supperError;

    /**
     * 根据错误码code匹配错误码
     *
     * @param code 错误码code
     * @return 错误码
     */
    public static ResponseEnum getErrorResponseEnum(Integer code) {
        if (code == null) {
            return SYS_ERROR;
        }
        return Arrays.stream(ResponseEnum.values()).filter(errorResponseEnum -> errorResponseEnum.code == code).findFirst().orElse(SYS_ERROR);
    }

}
