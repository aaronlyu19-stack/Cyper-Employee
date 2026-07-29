package cn.caijiajia.customercenter.operation.enums;

import cn.caijiajia.customercenter.operation.convert.ViewDataConvert;
import cn.caijiajia.customercenter.operation.service.maskRule.AddressRule;
import cn.caijiajia.customercenter.operation.service.maskRule.IdCardRule;
import cn.caijiajia.customercenter.operation.service.maskRule.PhoneRule;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.function.Function;

/**
 * 功能描述：视图枚举
 *
 * @author 视图枚举
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum CustomerViewAttributeEnum {
    /**
     * 视图枚举
     */
    NAME("name", "name", "姓名", TemplateTypeEnum.BASIC, null, null),
    GENDER("gender", "gender",  "性别", TemplateTypeEnum.BASIC, null, null),
    NATIONALITY("nationality", "nationality",  "国籍", TemplateTypeEnum.BASIC, null, null),
    PROFESSION_CODE("professionCode", "profession_code",  "职业", TemplateTypeEnum.BASIC, null, null),
    LATEST_DETAIL_ADDRESS("latestDetailAddress", "latest_detail_address", "最新联系地址", TemplateTypeEnum.BASIC,
            null, ViewDataConvert.getMaskValue(new AddressRule())),
    LATEST_MOBILE("latestMobile", "latest_mobile", "最新联系电话", TemplateTypeEnum.BASIC, null,
            ViewDataConvert.getMaskValue(new PhoneRule())),
    CERTIFICATE_TYPE("certificateType", "certificate_type",  "证件类型", TemplateTypeEnum.BASIC, null, null),
    CERTIFICATE_NO("certificateNo", "certificate_no", "证件号码", TemplateTypeEnum.BASIC, null,
            ViewDataConvert.getMaskValue(new IdCardRule())),
    // 身份证有效期
    CERTIFICATE_VALID("certificateValid", null,  "证件有效期",
            TemplateTypeEnum.BASIC, ViewDataConvert.getMapStringFunction(), null),
    ;


    private final String code;
    private final String mapKey;
    private final String desc;
    private final TemplateTypeEnum type;
    // 获取值方法
    private final Function<Map<String, Object>, String> filterValue;
    // 脱敏处理方法
    private final Function<String, String> maskValue;


    /**
     * 根据code获取描述信息
     *
     * @param code 属性字段
     * @return 描述
     */
    public static String getDesc(String code) {
        for (CustomerViewAttributeEnum customerViewAttributeEnum : CustomerViewAttributeEnum.values()) {
            if (customerViewAttributeEnum.getCode().equals(code)) {
                return customerViewAttributeEnum.getDesc();
            }
        }
        return code;
    }

}
