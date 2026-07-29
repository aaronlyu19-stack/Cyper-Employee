package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * @Classname ChannelBusinessErrorEnum
 * @Description 渠道处理层接口异常定义
 * 参考channel-service模块 common包的顺序，C0 为公共错误码
 * C0 公共模块
 * C1 准入
 * C2 账户
 * C3 银行卡
 * C4 协议
 * C5 授信
 * C6 借款
 * C7 还款
 * C8 用户
 * @Date 2020/7/13 10:35
 * @Created by LZB
 */
@AllArgsConstructor
@Getter
public enum ChannelBusinessErrorEnum {

    SUCCESS("C000", 0,"成功"),
    //借款相关错误代码
    PARAM_ERROR("C001", 1,"参数错误（自定义错误消息）"),
    SUBMIT_FAIL("C002",2, "提交失败"),
    SERVICE_ERROR("C005", 6,"系统异常"),
    REQUEST_NO_REPEAT("C006", 6,"请求序列号已经存在"),
    MOBILE_ERROR("C007", 7, "手机号格式非法"),
    NAME_ERROR("C008", 8, "姓名格式非法"),
    DECRYPT_ERROR("C009", 9, "参数解密异常"),
    ENCRYPT_ERROR("C010", 10, "参数加密异常"),
    SIGN_CHECK_ERROR("C011", 11, "参数验签异常"),
    SIGN_ERROR("C012", 12, "参数加签异常"),
    KEY_ERROR("C013", 13, "参数加密key异常"),
    CLIENT_ERROR("C014", 14, "客户端通用异常"),
    SERVICE_DEGRADATION("C015", 15, "服务端降级"),
    CALL_EXTERNAL_ERROR("C016", 16, "调用外部服务异常"),


    ACCESS_USER_EXIST("C101", 101, "存量客户"),
    ACCESS_REPEATED("C102", 102, "重复撞库"),
    ACCESS_CHECK_USER_ACCESS("C104", 104, "撞库前置检查异常"),
    ACCESS_CHECK_ACCESS_TYPE("C105", 105, "检查撞库类型异常"),
    ACCESS_ACCESS_FRONT("C106", 106, "撞库前置检查异常"),
    ACCESS_HANDLER_ACCESS_STRATEGY("C107", 107, "处理撞库策略返回异常"),
    ACCESS_LIGHT("C108", 108, "轻资产撞库异常"),
    ACCESS_AUDIT("C109", 109, "轻重资产同时撞库异常"),
    ACCESS_TIME_OUT("C110", 110, "撞库超时异常"),
    ACCESS_FAILED("C198", 198, "其他撞库失败"),
    ACCESS_ERROR("C199", 199, "撞库异常"),

    ACCOUNT_NOT_EXIST("C201", 201,"账户不存在"),
    ACCOUNT_CLOSED("C202", 202, "用户已注销"),
    ACCOUNT_CLOSE_CHECK_FAIL("C203", 203, "账户关闭校验失败"),
    ACCOUNT_CLOSE_ERROR("C203", 204, "账户关闭校异常"),

    SINGING_ERROR("C303",303, "进行协议支付绑卡操作发送动码失败"),
    CARD_VALID_ERROR("C304",304, "银行卡验证失败"),
    BIND_CARD_ERROR("C305", 305, "绑卡失败"),
    SET_DEFAULT_CARD_ERROR("C306", 306, "设置默认卡失败"),
    SEND_SING_CODE_ERROR("C307", 307, "发送签约短信失败"),
    SINGN_CARD_ERROR("C308",308, "进行协议支付验证码错误"),
    CARD_HAVE_SIGN("C310",310, "该卡已经被绑定，请填写其它银行卡"),
    CREDIT_CARD_ERROR   ("C311",311, "信用卡认证失败"),
    CARD_NOT_SIGN    ("C312",312, "卡片没有绑定协议支付"),
    VCODE_TEMPLATE_ERROR("C313", 313, "错误的验证码类型"),
    VCODE_SEND_ERROR("C314", 314, "验证码发送失败"),
    VCODE_SEND_NOT_FIND("C315", 315, "没有验证码发送记录"),
    VCODE_NEED_REPEAT_SEND("C316", 316, "需要重新发送验证码"),
    SAVE_AGREENO_ERROR("C317", 317, "保存代扣协议号异常"),
    VCODE_NOT_NEED_REPEAT_SEND("C318", 318, "轻资产不需要二次发送验证码"),
    BIND_CARD_SYSTEM_ERROR("C999", 999, "绑卡异常"),
    BIND_CARD_IMMEDIATELY("C320", 320, "非立即绑卡"),
    BIND_CARD_NO_IMMEDIATELY_SMS("C321", 321, "非立即绑卡,需要跳转绑卡页"),
    BIND_CARD_SIGN_ERR("C322", 322, "绑卡签约失败"),
    BIND_CARD_NEED_SIGN("C323", 323, "需要验签"),
    VCODE_EXPIRE("C324", 324, "验证码过期"),
    SMS_INTERVAL_ERROR("C325", 325, "短信发送太快，稍后重试"),
    NOT_SUPPORT_BANK("C326", 326, "不支持的银行卡"),
    UNBIND_CARD_ERROR("C327", 327, "解绑卡异常"),
    BIND_CARD_RECORD_NOT_FOUND("C328", 328, "未找到绑卡记录"),
    UNBIND_CARD_FAIL("C329", 329, "解绑卡失败"),
    DEFAULT_CARD_UNBIND_FAIL("C330", 330, "默认银行卡不能解绑"),

    CONTRACT_PAGE_ERROR_CODE    ("C401",401, "合同所属页面参数异常"),
    CONTRACTLIST_IS_NULL_CODE ("C402",402, "获取合同列表为空"),
    CONTRACT_NO_MATCH("C403",403, "未匹配到对应的contractType"),
    SIGN_CONTRACT_NOT_EXIST("C404",404, "签章协议不存在"),

    CREDIT_EXIST("C500", 500, "已经存在授信申请"),
    UNKONW_PHOTO("C501", 501, "审核照片或者活体识别文件无法获取"),
    CREDIT_NOT_EXIST("C502", 502, "不存在授信"),
    CREDIT_NOT_PASS("C503", 503, "还未通过的授信"),
    CREDIT_SUBMIT_HANDLE("C504", 504, "进件处理中的授信"),
    CREDIT_INFO_MISS("C505", 505, "进件资料信息缺失"),
    CREDIT_NAME_IDNO_ERROR("C506", 506, "姓名身份证号不匹配"),
    CREDIT_ACCOUNT_NOT_EXIST("C507",507, "进件开户失败"),
    CREDIT_BUILD_ACCESS_REQ_ERROR("C508",508, "进件撞库请求异常"),
    CREDIT_HANDLER_ACCESS_RESULT_ERROR("C509",509, "处理撞库结果异常"),
    CREDIT_HANDLER_CREDIT_STRATEGY_ERROR("C510",510, "进件策略结果处理异常"),
    CREDIT_REGISTER_USER_ERROR("C511",511, "进件开户异常"),
    CREDIT_PUSH_AND_GET_LBS_ERROR("C512",512, "获取资信经纬度异常"),
    CREDIT_BUILD_CREDIT_APPLY_REQ_ERROR("C513",513, "构建授信请求异常"),
    CREDIT_CREDIT_APPLY_ERROR("C514",514, "授信请求异常"),
    CREDIT_HANDLER_CREDIT_APPLY_ERROR("C515",515, "处理授信结果异常"),
    CREDIT_SYNC_NOT_FINAL_STATUS("C516", 516, "同步结果不是终态"),
    CREDIT_CREDIT_APPLY_REAL_NAME_OCCUPY("C517",517,"手机号正在实名中或已被占用"),
    CREDIT_CREDIT_APPLY_REAL_NAME_RE_EXECUT("C518",518,"手机号实名修改处理中"),
    CREDIT_FAILED("C598", 598, "其他授信失败"),
    CREDIT_ERROR("C599", 599, "授信异常"),


    REPEAT_ORDER("C601", 601, "订单号重复"),
    LIMIT_LESS("C602", 602, "额度不足"),
    USER_NOT_EXIST("C603", 603, "用户不存在"),
    ORDER_NOT_EXIST("C604", 604, "借款订单不存在"),
    LEND_FAIL("C605", 605, "放款失败"),
    USER_LEND_DATA_ERROR("C606", 606, "获取用户借款信息错误"),
    USER_LEND_ROUTE_ERROR("C607", 607, "调用用户资方路由接口错误"),
    USER_LEND_ROUTE_STAGES_ERROR("C608", 608, "获取用户资方路由分期信息错误"),
    USER_LEND_ROUTE_NOT_FIND("C609", 609, "没有路由到准确的资方"),
    NOT_SUPPORT_STAGE("C610", 610, "不支持的期数"),
    LEND_SUBMIT_FAIL("C611", 611, "借款提交失败"),
    NOT_SUPPORT_CHANNEL("C612", 612, "不支持的渠道"),
    LEND_TRIAL_FAIL("C613", 613, "借款试算失败"),
    LEND_CARD_NOT_EXIST("C614", 614, "没有设置默认借款卡"),
    REPAY_CARD_NOT_EXIST("C615", 615, "没有设置默认还款卡"),
    CARD_NOT_BIND("C616", 616, "没有绑定卡片"),
    EXCEED_EXIST("C617", 617, "存在逾期订单不允许借款"),
    LEND_NEED_VCODE("C618", 618, "借款需要短信验证码"),
    NOT_SUPPORT_AMOUNT("C619", 619, "不支持的金额"),
    REPEAT_SUBMIT_ERROR("C620", 620, "订单处理中不允许重复发起借款"),
    LEND_TRIAL_NOT_EXIST("C621", 621, "借款试算不存在"),
    ORDER_STATUS_ERROR("C622", 622, "订单已在处理中或已是终态，无法重新提交"),
    LEND_NEED_FACE("C623", 623, "借款需要人脸活体验证"),
    LEND_SUBMIT_RETRY("C504", 624, "订单下游重试中"),
    LEND_AUTH_NOT_PASS("C625", 625, "订单审核失败"),
    LEND_SUBMIT_HANDLE("C504", 504, "借款处理中"),
    LEND_CONTRACT_SYNC_FORBID("C505", 504, "当前订单状态不能同步协议"),
    NOT_USER_ORDER("C627", 627, "非该用户订单"),
    USER_LIMIT_EXPIRED("C628", 628, "用户额度已过期"),
    EXTERNAL_COMPREHENSIVE_RATE_EXCEED("C629", 629, "外部综合费率超限"),

    USER_EXIST("C801", 801, "用户已经存在"),
    USER_REGISTER_ERROR("C802", 802, "用户注册异常"),
    FILE_SUBMIT_HANDLE("C803", 504, "文件处理中"),


    ORDER_NO_PLAN("C701", 701, "只有借款成功或者结清订单才有还款计划"),
    REPAY_PLAN_FAIL("C702", 702, "获取还款计划失败"),
    OVERDURE_REPAY_OFF_ERROR("C703", 703, "存在逾期不可结清还款或试算"),
    NO_CAN_REPAY_PLAN("C704", 704, "不存在这个可还款的计划"),
    REPAY_TRIAL_FAIL("C705", 705, "获取还款试算结果失败"),
    REPAY_ORDER_NOT_EXIST("C706", 706, "还款订单不存在"),
    REPAY_TYPE_NOT_SUPPORT("C707", 707, "不支持的还款方式"),
    ORDER_REPAY_ONLY_ONE("C708", 708, "按顺序还款只支持1期"),
    SINGLE_REPAY_ORDER_ERROR("C709", 709, "按顺序还款不可跨期"),
    REPAY_LIST_ERROR("C711", 711, "还款计划列表不正确"),
    REPEAT_REPAY("C712", 712, "还款序列号重复"),
    REPAY_FAIL("C713", 713, "还款失败"),
    REPAY_SUBMIT_FAIL("C714", 714, "还款提交失败"),
    REPAY_STATUS_ERROR("C715", 715, "订单已在处理中或已是终态，无法重新提交"),
    // 订单已出让或核销
    REPAY_ORDER_SOLD_ERROR("C716", 716, "订单已出让，还款失败"),
    REPAY_FRONT_CALL_ERROR("C717", 717, "还款校验请求失败"),
    REPAY_FRONT_CHECK_ERROR("C718", 718, "还款校验校验失败"),

    REPAY_SUBMIT_ERROR("C719", 719, "还款提交异常-%s"),

    REPAY_TRIAL_ERROR_AMOUNT_REPAY_LESS_TRIAL("C720", 720, "还款试算异常-还款金额小于试算金额"),

    REPAY_TRIAL_ERROR_AMOUNT_REPAY_NOT_EQUALS_TRIAL("C721", 721, "还款试算异常-还款金额不等于试算金额"),

    REPAY_ORDER_DATA_SAVE_ERROR("C722", 722, "还款订单报错异常"),

    REPAY_NOT_NOT_SUPPORT_SETTLE_ADVANCE("C723", 723, "不支持提前结清"),

    COUPON_QUERY_ERROR("C801", 801, "券信息查询异常"),
    LEND_COUPON_QUERY_ERROR("C802", 802, "获取借款可用券信息异常"),

    LOAN_SYNC_ERROR("C901", 901, "同步账务失败"),

    ;
    /**
     * 响应码
     **/
    private String code;

    private int innerCode;
    /**
     * 描述
     **/
    private String msg;

    public static boolean isServiceError(String errorCode){
        return StringUtils.equals(SERVICE_ERROR.getCode(),errorCode);
    }

    public static ChannelBusinessErrorEnum instance(int code){
        return Arrays.stream(values()).filter(it->it.getInnerCode() == code).findFirst().orElse(null);
    }



}