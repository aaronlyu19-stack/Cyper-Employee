package cn.caijiajia.paymentengine.common.enums;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @description: 响应码
 * @author: wuqingwu
 * @create: 2021/11/04 11:48
 */
public enum  HBCode implements IErrorRepCode {

    /**
     * 前3位为系统识别码  108
     * 中间2位为错误码分类
     *      01：内部系统错误
     *      02：内部业务错误
     *      03：下游服务异常
     *      04：下游业务错误，一般是根据下游业务错误映射过来的。此项见配置paymentengine_fail_code_config_item,此处不应给予定义
     * 后4位为错误编码
     */

    /************************* hbCode 标准code  start  此code需配置字典共前台查询***********************/
    HBCODE_SUCCESS_CODE(108000000,"成功"),
    HBCODE_DEFAULT_CODE(108999999,"失败"),//默认错误码,未知异常,详见具体描述

    PAYMENT_ENGINE_SYSTEM_ERROR(108010001,"系统忙不过来啦"),
    COMMON_TASK_SUBMIT_ERROR(108010002,"系统忙不过来啦，排队中....."),
    BIZ_FLOW_EXECUTE_ERROR(108010003,"流程执行异常,请稍后重试"),
    DB_APPLY_DEAL_ERROR(108010004,"数据库操作异常"),

    SUPPORTED_BANK_EMPTY_ERROR(108020001,"获取支持的银行列表为空"),
    CARD_APPLY_REDUNDANCY(108020002,"请求流水号重复"),
    RESP_DATA_EMPTY_ERROR(108020003,"未获取到数据"),
    USER_INFO_EMPTY_ERROR(108020004,"未获取到用户信息"),
    USER_NAME_UN_SAME_ERROR(108020005,"用户名称不一致"),
    USER_NAME_EMPTY_ERROR(108020006,"用户名称为空"),
    PARAMS_EMPTY_ERROR(108020007,"参数不能为空,%s"),
    CARD_INFO_EMPTY_ERROR(108020008,"未获取到卡相关信息"),
    CARD_NO_UN_SAME_ERROR(108020009,"卡号不匹配"),
    STRATEGY_REJECT_ERROR(108020010,"策略返回异常"),
    SERIAL_NOT_EXIST_ERROR(108020011,"流水号不存在:%s"),
    SERIAL_ALREADY_FINISHED_ERROR(108020012,"该流水号已验证通过,无需再次验证:%s"),
    PARAMS_VALUE_ERROR(108020013,"参数值错误:%s"),
    SERIAL_UN_SAME_ERROR(108020014,"流水号不匹配:%s,%s"),
    CARD_INFO_ERROR(108020015,"卡相关信息错误,%s"),
    EXT_INFO_LIMIT_ERROR(108020016,"请求对象包含非法key,请联系系统O确认"),
    USER_INFO_ERROR(108020017,"用户信息错误,请绑定本人名下的银行卡"),
    REAL_NAME_CARD_CONTRACT_ERROR(108020018,"未获取到实名卡信息"),
    REAL_NAME_USER_INFO_ERROR(108020019,"该卡已被其他实名用户绑定"),

    GET_BANK_PARAM_ERROR(108030001,"获取银行参数异常"),
    BIND_CARD_CHANNEL_EMPTY_ERROR(108030002,"未获取到绑卡渠道"),
    BIND_CARD_CHANNEL_ERROR(108030003,"渠道方响应异常,请稍后重试"),
    BIND_CARD_RESP_ERROR(108030004,"绑卡响应异常,请稍后重试"),
    SET_DEFAULT_CARD_ERROR(108030005,"设置默认卡失败，请去我的银行卡主动设置"),
    BIND_CARD_CHANNEL_NOT_SEND_CODE_ERROR(108030006,"发码异常,渠道方不进行发送验证码"),
    CONFIRM_BIND_CARD_DATA_ERROR(108030007,"原数据状态不正常,不支持绑卡"),
    BIND_CARD_NO_RESULT_ERROR(108030008,"合作方绑卡未获取到卡信息"),
    CUSTOMER_CENTER_RESP_ERROR(108030009,"客户中心接口响应异常"),
    SHARE_CONTRACT_INFO_ERROR(108030010,"协议信息共享失败"),

    UN_BIND_CARD_ERROR(108030011,"卡不存在或卡未绑定"),
    UN_BIND_FUND_CONFIG_ERROR(108030012,"资方属性获取异常"),
    UN_BIND_ONLY_CARD_ERROR(108030013,"需至少保留一张平台支持卡"),
    UN_BIND_NONE_FUND_DEFAULT_CARD_ERROR(108030014,"%s资方无默认卡,请先设置默认卡"),
    UN_BIND_FUND_DEFAULT_CARD_ERROR(108030015,"该卡为%s资方默认卡,不可解绑"),
    UN_BIND_NONE_DEFAULT_CARD_ERROR(108030016,"暂无默认卡,请先设置默认卡"),
    UN_BIND_DEFAULT_CARD_ERROR(108030017,"默认卡不可解绑,请先更换默认卡"),
    UN_BIND_ORDER_INFO_ERROR(108030018,"订单获取异常,请稍后重试"),



    /************************* hbCode 标准code  end      ********************************************/
    //以下错误码不需对外映射,只是内部打印日志使用
    COMMON_MESSAGE_PRODUCER_ERROR(1003, "消息%s发送出错，请及时处理"),
    ;

    private int code;
    private String msg;


    HBCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}