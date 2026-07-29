package cn.caijiajia.customercenter.base.enums;

/**
 * logmonitor日志key
 *
 * @author 黄昊
 * @date 2024/7/29 2:23 PM
 */
public enum LogMonitorKeyEnum {

    /**
     * 绑卡流程双写异常
     */
    BIND_CARD_DOUBLE_WRITE_ERR("bind_card_double_write_err", "绑卡流程双写异常"),
    UPDATE_CARD_DOUBLE_WRITE_ERR("update_card_double_write_err", "根据cardid修改卡信息双写异常"),
    UPDATE_CARD_MOBILE_DOUBLE_WRITE_ERR("update_car_mobile_double_write_err", "修改卡绑定手机号双写客户中心双写异常"),
    REMOVE_BIND_RELATION_DOUBLE_WRITE_ERR("remove_bind_relation_double_write_err", "移除绑定关系双写客户中心双写异常"),
    DEFAULT_CARD_DOUBLE_WRITE_ERR("default_card_double_write_err", "默认卡设置双写客户中心双写异常"),


    /**
     * 客户地址解析、号码、补件
     */
    QUERY_CUSTOMER_PARSE_ADDRESS_INFO("parse_customer_address_read_write_err","客户地址解析读取写入异常"),
    SAVE_CUSTOMER_CONTACT_COLLECTION_BATCH("save_customer_contact_collection_batch_write_err","客户批量号码服务写入异常"),
    SAVE_CUSTOMER_CONTACT_COLLECTION("save_customer_contact_collection_write_err","客户号码服务写入异常"),

    SUBMIT_CUSTOMER_SUPPLEMENT_INFO("submit_customer_supplement_write_err","客户补件信息写入异常"),
    UPDATE_CUSTOMER_SUPPLEMENT_INFO("submit_customer_supplement_update_err","客户补件信息写入异常"),
    UPDATE_CUSTOMER_COMPANY_PROPERTY("submit_customer_company_property_err","客户公司信息写入异常"),


    /**
     * 客户信息
     */
    CUSTOMER_CREATE_DOUBLE_WRITE_ERR("customer_create_double_write_err","客户信息创建双写异常"),
    CUSTOMER_UPDATE_DOUBLE_WRITE_ERR("customer_update_double_write_err","客户信息修改双写异常"),
    CUSTOMER_CERTIFICATE_DOUBLE_WRITE_ERR("customer_certificate_double_write_err","客户证件信息双写异常"),
    CUSTOMER_MOBILE_DOUBLE_WRITE_ERR("customer_mobile_double_write_err","客户联系信息双写异常"),
    CUSTOMER_CONTACT_DOUBLE_WRITE_ERR("customer_mobile_double_write_err","客户联系人双写异常"),
    CUSTOMER_ADDRESS_DOUBLE_WRITE_ERR("customer_address_double_write_err","客户地址双写异常"),
    /**
     * 查询客户信息
     */
    QUERY_CUSTOMER_INFO_ERR("query_customer_info_err", "查询客户信息异常"),


    ;

    private final String logMonitorKey;

    private final String errMsg;

    LogMonitorKeyEnum(String logMonitorKey, String errMsg) {
        this.logMonitorKey = logMonitorKey;
        this.errMsg = errMsg;
    }

    public String getLogMonitorKey() {
        return logMonitorKey;
    }

    public String getErrMsg() {
        return errMsg;
    }
}
