package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

/**
 * 错误码
 *  <p>如果异常可以重试，要和不可重试的异常区分code码</p>
 *
 * @author 林选伟
 * @date 2024/4/23 16:53
 */
@AllArgsConstructor
@Getter
public enum CodeEnum {
    /**
     * 异常码定义
     */
    SUCCESS(200, "SUCCESS", false),

    /**
     * 通用异常，1000XX
     */
    CUSTOMER_NOT_EXIST(100001, "客户不存在", false),
    USER_NOT_EXIST(100002, "用户不存在", false),
    USER_CLOSE_ERROR(100003, "用户已注销", false),
    USER_VERIFY_ERROR(100004, "用户校验异常", false),
    USER_CUSTOMER_NO_UID_MATCH_ERROR(100005, "用户异常：UID和客户号不匹配", false),
    CUSTOMER_NOT_REAL_NAME(100006, "客户未实名", false),
    QUERY_PARAMS_MISSING_ERR(1000012, "查询参数缺失，请检查调用参数", false),
    CUSTOMER_STATUS_CLOSE_ERROR(1000013, "客户状态校验异常:客户已注销，不允许修改", false),

    /**
     * 创建、更新客户信息类异常，101XXX
     */
    ERR_CALL(101001, "未创建客户，不允许调用更新接口, 请先创建客户", false),
    ERR_CUSTOMER_NO(101002, "序号发生器错误，客户号生成失败", false),
    CREATE_CUSTOMER_VERIFY_ERR(101003, "客户信息校验异常:未知原因", false),
    CCVE_CUSTOMER_REALNAMED_OTHER_CERTIFICATE_NO(101003, "客户信息校验异常:用户已用其他身份证提交或实名过", false),
    CCVE_CUSTOMER_REALNAMED_ERROR(101003, "客户信息校验异常:客户已实名，无法创建", false),
    CCVE_CERTIFICATE_NO_EXIST(101003, "客户信息校验异常:证件号已被使用", false),
    CCVE_CERTIFICATE_NO_EMPTY(101003, "客户信息校验异常:证件号码信息为空", false),
    CCVE_CERTIFICATE_NO_ERROR(101003, "客户信息校验异常:证件号码异常", false),
    CCVE_CERTIFICATE_NO_DIFF_ERROR(101003, "客户信息校验异常:证件号码同现有不一致", false),
    CCVE_CERTIFICATE_VALID_FROM_ERROR(101003, "客户信息校验异常:证件有效期开始日期异常", false),
    CCVE_CERTIFICATE_VALID_TO_ERROR(101003, "客户信息校验异常:证件有效期结束日期异常", false),
    CCVE_SOURCE_APPLICATION_EMPTY(101003, "客户信息校验异常:该场景下来源系统不能为空", false),
    CCVE_APPLICATION_NOT_SUPPORT_SCENE(101003, "客户信息校验异常:来源系统不支持场景操作", false),
    CCVE_CUSTOMER_TEMPLATE_VERIFY_ERROR(101003, "客户信息校验异常:客户信息模板校验错误", false),
    CCVE_CUSTOMER_INCOME_VERIFY_ERROR(101003, "客户信息校验异常:客户收入上下限校验异常", false),
    CCVE_CUSTOMER_INCOME_NEGATIVE_ERROR(101003, "客户信息校验异常:客户收入上下限为负值", false),
    CCVE_ID_CARD_IMG_NO_CHANGE_ERROR(101003, "客户信息校验异常:身份证证件影像件变更异常，数据发生变更时影像件未变更", false),
    CCVE_NATION_ERROR(101003, "客户信息校验异常:民族异常", false),
    // 异常可以重试，和不可重试的异常区分code码
    CCVE_CUSTOMER_REALNAMED_OCCUPY_ERROR(101004, "客户信息校验异常:存在实名处理中客户，暂时无法创建", true),
    CUSTOMER_UPDATE_VERIFY_ERR(101101, "客户修改校验异常:未知原因", false),
    CUSTOMER_PROFESSION_CODE_ERR(101102, "职业信息异常", false),

    ERR_SAVE_CUSTOMER_HASH(101003, "处理客户hash数据异常", false),
    ERR_SAVE_CUSTOMER_PROPERTY(101003, "处理客户资产数据异常", false),

    /**
     * 客户实名类异常：1012XX
     */
    CUSTOMER_REALNAME_VERIFY_ERR(101201, "客户实名校验异常:未知原因", false),
    CRVE_CUSTOMER_REALNAME_STATUS_ERROR(101201, "客户实名校验异常:客户实名状态非待实名", false),
    CRVE_CUSTOMER_REALNAME_REQ_STATUS_ERROR(101201, "客户实名校验异常:客户实名请求状态异常", false),
    CRVE_CUSTOMER_CERTIFICATE_EMPTY(101201, "客户实名校验异常:客户证件号为空", false),
    CRVE_CUSTOMER_REALNAME_TIME_EXIST(101201, "客户实名校验异常:实名时实名时间为空", false),
    CRVE_CUSTOMER_REALNAMEED(101202, "客户实名校验异常:客户已经实名", false),
    /**
     * 客户信息查询类异常：102XXX
     */
    CUSTOMER_QUERY_PARAMS_MISSING_ERR(102001, "客户查询参数缺失", false),
    CQPME_INFO_TYPE_EMPTY(102001, "客户查询参数缺失:查询信息类型为空", false),
    CQPME_UID_OR_CUSTOMER_EMPTY(102001, "客户查询参数缺失:客户号或uid或证件为空", false),
    CQPME_CHANNEL_EMPTY(102001, "客户查询参数缺失:查询渠道相关信息时渠道为空", false),
    CQPME_PROPERTY_NO_EXIST(102001, "查询客户资产类型缺失", false),
    CQPME_QUERY_DATA_LARGE(102001, "查询数据量过大", false),

    /**
     * 客户联系信息类异常：103XXX
     */
    CUSTOMER_CONTRACT_PARAMS_ERR(103001, "客户联系人创建参数异常", false),
    CCPE_CONTACT_MOBILE_EMPTY(103001, "客户联系人创建参数异常:联系人手机号为空", false),
    CQPME_CONTACT_NAME_EMPTY(103001, "客户联系人创建参数异常:联系人姓名为空", false),
    CQPME_CONTACT_ORDER_ERR(103001, "客户联系人创建参数异常:联系人顺位异常", false),
    CQPME_CONTACT_RELATION_ERR(103001, "客户联系人创建参数异常:联系人关系异常", false),
    CQPME_CONTACT_MOBILE_ERR(103001, "客户联系人创建参数异常:联系人手机号为本人手机号", false),

    /**
     * 客户地址解析类异常：104XXX
     */
    CUSTOMER_PARSE_ADDRESS_ERR(104001, "不支持的addressType", false),
    PARSE_ADDRESS_ERR(104002,"地址解析异常", false),
    AREA_NOT_EXIST(104003,"地区不存在", false),
    ADDRESS_NOT_EMPTY(104004,"地址不能全为空", false),
    DIVISION_CODE_NOT_MATCH(104005,"省市区码不匹配", false),
    CITY_AREA_NOT_EXIST(104006,"市和区不存在", false),
    /**
     * 补件信息类：105XXX
     */
    CUSTOMER_SUPPLEMENT_NOT_EXIST(1050001, "补件信息不存在", false),


    ERR_CARD_NO_INVALID(1000013, "不支持此银行卡", false),

    ERR_CARD_NOT_EXISTS(1000014, "卡信息不存在", false),

    CARD_NOT_SUPPORT_OPERATION(1000016, "不支持的卡操作类型", false),

    CARD_HAD_BIND(1000017, "该卡已绑定，不允许重复绑定", false),

    CARD_NOT_BIN_CHANNEL(1000018, "不支持的卡绑定渠道", false),

    ERR_CARD_NOT_BINDED(1000019, "银行卡未绑定", false),

    ERR_CARD_2RD_BIND(1000020, "该卡已绑定其他用户", false),

    CARD_BIND_CHANNELS_NOT_NULL(1000021, "卡绑定渠道不能为空", false),

    PUT_CARD_INSERT_ERR(1000022, "卡数据插入异常，绑卡失败", false),

    UNBIND_CHANNEL_TO_CARD(1000023, "该卡未绑定该渠道", false),

    PUT_CARD_UPDATE_ERR(1000024, "卡数据修改异常", false),

    CARD_REAL_NAME_PARAMS_DEFICIENCY_ERR(1000025, "卡实名参数缺失", false),

    DEFAULT_CARD_SET_PARAMS_DEFICIENCY_ERR(1000026, "默认卡设置参数缺失", false),

    CARD_NO_NOT_NULL(1000027, "卡号不能为空", false),

    CARD_TYPE_NOT_NULL(1000028, "卡类型不能为空", false),

    CERTIFICATE_NO_NOT_NULL(1000028, "证件号不能为空", false),

    CERTIFICATE_TYPE_NOT_NULL(1000029, "证件类型不能为空", false),

    USER_NAME_NOT_NULL(1000030, "用户姓名不能为空", false),

    CARD_BIND_CHANNEL_NULL(1000031, "未查询到该卡与渠道的绑定关系", false),

    ERR_UID_NOT_EXISTS(1000032, "uid不在安全列表中", false),

    REMOVE_BIND_RELATION_CHANNEL_DEFICIENCY_ERR(1000033, "移除卡绑定渠道关系参数缺失", false),

    REMOVE_BIND_RELATION_BUSINESS_DEFICIENCY_ERR(1000034, "移除卡绑定业务默认卡参数缺失", false),

    REMOVE_BIND_RELATION_ASSET_DEFICIENCY_ERR(1000035, "移除卡绑定资方默认卡关系参数缺失", false),

    ERROR(99999, "未知错误", false),

    /**
     * dataphin 异常 20
     */
    // 数据导出异常 2010XX
    DP_TABLE_EMPTY(201001, "请求参数异常", false),
    DATA_CLASS_CONSTRUCTOR_ERROR(201002, "数据类的构造器异常：请检查是否有无参构造器", false),
    NOT_DP_IMPORT_ERROR(201003, "非dp导出的数据", false),
    IMPORT_DATA_EMPTY(201004, "导入的数据为空", false),

    /**
     * oss 桶下载异常 30
     */
    // 从s3服务器下载文件出错
    S3_DOWNLOAD_FILE_ERROR(301001, "从s3服务器下载文件出错", false),
    ;

    // 可重试的code <如果异常可以重试，要和不可重试的异常区分code码>
    private final static Set<Integer> CAN_RETRY_CODE;

    static {
        CAN_RETRY_CODE = new HashSet<>();
        CodeEnum[] values = values();
        for (CodeEnum codeEnum : values) {
            if (codeEnum.isCanRetry()) {
                CAN_RETRY_CODE.add(codeEnum.getCode());
            }
        }
    }

    /**
     * 码值
     */
    private final int code;

    /**
     * 错误码描述
     */
    private final String desc;

    /**
     * 异常可重试
     */
    private final boolean canRetry;

    /**
     * 是否可重试
     * <如果异常可以重试，要和不可重试的异常区分code码>
     *
     * @param code  异常码
     * @return  是否可重试：true：可重试；false：不可重试
     */
    public static boolean canRetry(int code) {
        return CAN_RETRY_CODE.contains(code);
    }

}
