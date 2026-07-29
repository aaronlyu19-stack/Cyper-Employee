package cn.caijiajia.customercenter.operation.enums;

import cn.caijiajia.customercenter.operation.convert.ViewDataConvert;
import cn.caijiajia.customercenter.operation.service.maskRule.AddressRule;
import cn.caijiajia.customercenter.operation.service.maskRule.IdCardRule;
import cn.caijiajia.customercenter.operation.service.maskRule.PhoneRule;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.Function;

/**
 * 功能描述：客户信息变更日志解析处理枚举
 *
 * @author 客户基本信息视图枚举
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum ChangeLogFilterEnum {
    /**
     * 视图枚举
     */
    NAME("name", "$.customerMainInfo.name", "姓名", null, null),
    GENDER("gender", "$.customerMainInfo.gender", "性别", null, null),
    NATIONALITY("nationality", "$.customerMainInfo.nationality", "国籍", null, null),
    NATION("nation", "$.customerMainInfo.nation", "民族", null, null),
    IDENTIFICATION_ADDRESS("identificationAddress", "$.customerMainInfo.identificationAddress", "身份证地址", null,
            ViewDataConvert.getMaskValue(new AddressRule())),
    ISSUE_GROUP("issueGroup", "$.customerMainInfo.issueGroup", "发证机关", null,  null),
    BIRTHDAY("birthday", "$.customerMainInfo.birthday", "出生日期", null,  null),
    PROFESSION_CODE("professionCode", "$.customerMainInfo.professionCode", "职业", null,  null),
    LATEST_DETAIL_ADDRESS("latestDetailAddress", "$.customerMainInfo.latestDetailAddress", "最新联系地址",
            null, ViewDataConvert.getMaskValue(new AddressRule())),
    LATEST_MOBILE("latestMobile", "$.customerMainInfo.latestMobile", "最新联系电话",
            null, ViewDataConvert.getMaskValue(new PhoneRule())),
    CERTIFICATE_TYPE("certificateType", "$.customerMainInfo.certificateType", "证件类型", null, null),
    CERTIFICATE_NO("certificateNo", "$.customerMainInfo.certificateNo", "证件号码",
            null, ViewDataConvert.getMaskValue(new IdCardRule())),
    CERTIFICATE_VALID_FROM("certificateValid", "$.customerMainInfo.certificateValidFrom", "证件有效期开始", null, null),
    CERTIFICATE_VALID_TO("certificateValidTo", "$.customerMainInfo.certificateValidTo", "证件有效期结束", null, null),
    MOBILE_CODE("mobileCode", "$.customerMainInfo.mobileCode", "手机国籍区号", null, null),
    RESIDENCE_STATUS("residenceStatus", "$.customerMainInfo.residenceStatus", "居住状况", null, null),
    WORK_COMPANY_NAME("workCompanyName", "$.customerMainInfo.workCompanyName", "当前工作单位", null, null),
    HAS_DEAD("hasDead", "$.customerMainInfo.hasDead", "是否死亡", ViewDataConvert.enumConvertValue("BOOLEAN"), null),
    REAL_NAME("realname", "$.customerMainInfo.realname", "是否实名状态",
            ViewDataConvert.enumConvertValue("BOOLEAN"), null),
    REAL_NAME_TIME("realnameTime", "$.customerMainInfo.realnameTime", "实名时间", ViewDataConvert.formatTimeValue(), null),
    STATUS("status", "$.customerMainInfo.status", "客户状态",  ViewDataConvert.enumConvertValue("CustomerStatusEnum"), null),
    ;


    // code
    private final String code;
    // jsonPath 名称
    private final String path;
    // 对应名称
    private final String name;
    // 数据格式转换
    private final Function<Object, String> convertValue;
    // 脱敏处理方法
    private final Function<String, String> maskValue;


    /**

     * 根据代码获取掩码处理后的值。
     * 通过遍历MainInfoViewAttributeEnum枚举，找到与给定代码匹配的枚举项，然后应用其掩码值处理给定的值。
     * 如果没有找到匹配的枚举项或掩码值为null，则直接返回原始值。
     *
     * @param code  属性代码，用于查找对应的枚举项。
     * @param value 需要进行掩码处理的值。
     * @return 掩码处理后的值，如果找不到匹配的枚举项或掩码处理不存在，则返回原始值。
     */
    public static String getMask(String value, String code) {
        if (StringUtil.isBlank(value)) {
            return null;
        }
        // 遍历枚举常量，寻找匹配的code
        for (CustomerViewAttributeEnum customerViewAttributeEnum : CustomerViewAttributeEnum.values()) {
            // 如果当前枚举项的code与输入的code不匹配，则跳过当前枚举项
            if (!customerViewAttributeEnum.getCode().equals(code)) {
                continue;
            }
            // 如果当前枚举项的掩码值为null，则直接返回原始值
            if (customerViewAttributeEnum.getMaskValue() == null) {
                return value;
            }
            // 应用当前枚举项的掩码值处理给定的value，并返回处理后的结果
            return customerViewAttributeEnum.getMaskValue().apply(value);
        }
        // 如果遍历完所有枚举项后仍未找到匹配的code，则返回原始的value
        return value;
    }


}
