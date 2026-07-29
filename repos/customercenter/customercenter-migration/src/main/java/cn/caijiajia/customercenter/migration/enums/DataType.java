package cn.caijiajia.customercenter.migration.enums;

import cn.caijiajia.customercenter.migration.card.service.*;
import cn.caijiajia.customercenter.migration.customer.service.*;
import cn.caijiajia.customercenter.migration.customer.service.property.CustomerPropertyMoveService;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.synhandle.customer.*;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据类型枚举
 *
 * @author 付晓飞
 * @date 2024/6/24 4:32 下午
 */
@Getter
public enum DataType {

    /**
     * 卡历史数据迁移
     */
    CARD("卡历史数据迁移", "card.card", "card_data_move", CardHistoryDataMoveService.class, "card"),
    CARD_TRANS_LOG("卡操作记录数据迁移", "card.card_trans_log", "card_trans_log", CardTransLogDataMoveService.class, "card_trans_log"),
    CLOSED_USER_BACKUP_INFO("卡注销备份数据迁移", "card.closed_user_backup_info", "closed_user_backup_info", ClosedUserBackupInfoDataMoveService.class, "card"),
    CONTRACT_LOG("卡协议数据迁移", "card.contract_log", "contract_log", ContractLogDataMoveService.class, "card"),
    PRE_BIND_CARD("预绑卡数据迁移", "card.pre_bind_card", "pre_bind_card", PreBindCardHistoryDataMoveService.class, "card"),
    PRE_BIND_CARD_CHANNEL("预绑卡数据迁移", "card.pre_bind_card", "pre_bind_card", PreBindCardChannelFixService.class, "card"),
    CARD_FEATURE("卡特征数据迁移", "paymentengine.card_feature", "card_feature", CardFeatureDataMoveService.class, "card"),

    // MQ 迁移类型
    CUSTOMER_HASH("客户哈希迁移", "user_hash", "customer_hash", CustomerHashMoveService.class, "hash_contact"),
    CARD_HASH("客户卡哈希迁移", "user_certificate_hash", "customer_hash", CardHashMoveService.class, "hash_contact"),
    CUSTOMER_COLLECTION("客户号码迁移", "contact_collection", "customer_collection", CustomerContactCollectionMoveService.class, "hash_contact"),
    CUSTOMER_PARSE_ADDRESS_INFO("客户地址解析迁移", "user_address_parse_info", "customer_parse_address_info", CustomerParseAddressInfoMoveService.class, "address"),
    CUSTOMER_SUPPLEMENT_INFO("客户补件信息", "user_supplement_info", "customer_supplement_info", CustomerSupplementInfoMoveService.class, "supplement"),
    CUSTOMER_PROPERTY_INFO("客户车辆、房产、公积金、学历补件数据迁移", "personas.user_supplement_info", "customer_property_info", CustomerPropertyMoveService.class, "supplement"),
    CUSTOMER_COMPANY_INFO("客户公司数据迁移", "applycenter.get_company_info_log", "customer_company_info", CustomerCompanyMoveService.class, "company"),


    // 客户信息迁移类型
    CUSTOMER_REALNAME_INFO("客户实名信息迁移", "card.user", "card_user", UserRealNameSynHandle.class, "customer"),
    CUSTOMER_INFO("客户信息迁移", "personas.user_apply_info", "customer_info", UserApplyInfoSynHandle.class, "customer"),
//    CUSTOMER_INFO_TWO("客户信息比对", "personas.user_apply_info", "customer_info_two", UserApplyInfoSynHandle.class, "customer"),
    CUSTOMER_CHANNEL_INFO("客户渠道信息迁移", "personas.user_apply_channel_info", "customer_channel_info", UserApplyChannelInfoSynHandle.class, "customer"),
    CUSTOMER_INFO_MODIFY("客户信息变更迁移", "personas.user_apply_info_modify", "customer_info_modify", UserApplyInfoModifySynHandle.class, "customerInfoModify"),
    CUSTOMER_CONTACT_INFO("客户联系人信息迁移", "personas.user_contact_info", "customer_contact_info", UserContactSynHandle.class, "customer"),
    CUSTOMER_CONTACT_CHANNEL_INFO("客户联系人信息迁移", "personas.user_contact_channel_info", "customer_contact_channel_info", UserContactChannelSynHandle.class, "customer"),
    CUSTOMER_DELETE_INFO("客户删除迁移", "personas.user_del", "user_del", null, "customer"),
    CUSTOMER_CLOSE_INFO("客户注销迁移", "personas.user", "user_close", UserSynHandle.class, "customer"),
    CUSTOMER_WORK_INFO("客户工作信息迁移", "job", "customer_work_info", UserJobSynHandle.class, "customer"),
    CUSTOMER_CONTACT_LOG_INFO("客户联系人历史log迁移", "personas.user_contact_log", "customer_contact_log", UserContactLogSynHandle.class, "customer"),

    // 数据修复
    CUSTOMER_MAIN_INFO_FIX("客户主信息修复", "customer.customer_main_info", "customer_main_info", CustomerMainInfoSynHandle.class, "mainInfo"),
    CUSTOMER_MAIN_INFO_FIX2("客户主信息修复", "customer.customer_main_info", "customer_main_info", CustomerMainInfoFixHandle.class, "mainInfo"),

    PERSONAS_USER("客户号-uid映射关系迁移", "personas.user", "customerno_uid_mapping", CustomerNoMoveService.class, "customerno_uid_mapping"),

    //支付宝账户数据迁移
    ALIPAY_ACCOUNT("支付宝账户数据迁移", "personas.user_account_info", "alipay_account", AlipayAccountSynHandle.class, "alipay_account"),
    ;

    DataType(String desc, String dataTable, String lockKey, Class<? extends IDataSynHandle<? extends ISynData>> handleClass, String grayConfigName) {
        this.desc = desc;
        this.dataTable = dataTable;
        this.lockKey = lockKey;
        this.handleClass = handleClass;
        this.grayConfigName = grayConfigName;
    }

    /**
     * 数据类型描述
     */
    private final String desc;

    /**
     * 数据表
     */
    private final String dataTable;

    /**
     * 锁key
     */
    private final String lockKey;

    /**
     * 处理类
     */
    private final Class<? extends IDataSynHandle<? extends ISynData>> handleClass;

    /**
     * 灰度配置名称
     */
    private final String grayConfigName;

    /**
     * 根据表名获取对应的数据类型列表
     *
     * @param tableName 要查询的表名
     * @return 数据类型列表
     */
    public static List<DataType> getDataTypesByTable(String tableName) {
        List<DataType> list = new ArrayList<>();
        for (DataType value : values()) {
            if (StringUtils.equals(value.dataTable, tableName) || StringUtils.contains(tableName, value.dataTable)) {
                list.add(value);
            }
        }
        return list;
    }

    /**
     * 根据表名获取对应的数据类型列表
     *
     * @param tableName 要查询的表名
     * @return 数据类型列表
     */
    public static List<DataType> getDataTypesByTableAllMatch(String tableName) {
        List<DataType> list = new ArrayList<>();
        for (DataType value : values()) {
            if (StringUtils.equals(value.dataTable, tableName)) {
                list.add(value);
            }
        }
        return list;
    }

}
