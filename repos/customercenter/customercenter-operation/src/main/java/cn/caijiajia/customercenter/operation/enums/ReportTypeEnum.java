package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：信息模板字段上报类型
 * 备注：
 * 小贷和融担虽然是都需要上报到金融办，但是由于业务不同，字段级别：相同字段是否上报金融办不完全相同
 * 数禾科技作为金融科技主体，是需要上报到所有类型
 *
 * @author 刘豪
 * @date 2024/5/23 15:06
 */
@AllArgsConstructor
@Getter
public enum ReportTypeEnum {
    /**
     * 信息模板字段上报类型
     */
    CREDIT("CREDIT", "征信上报"),

    FOCUSLOAN_REPORT("FOCUSLOAN_REPORT", "小贷上报金融办"),

    GUARANTEE_REPORT("GUARANTEE_REPORT", "融担上报金融办"),
    ;
    private final String code;
    private final String desc;


    /**
     * 根据code获取描述信息
     *
     * @param code 编码
     * @return 描述
     */
    public static String getDesc(String code) {
        for (ReportTypeEnum templateCodeAttributeEnum : ReportTypeEnum.values()) {
            if (templateCodeAttributeEnum.getCode().equals(code)) {
                return templateCodeAttributeEnum.getDesc();
            }
        }
        return code;
    }

}
