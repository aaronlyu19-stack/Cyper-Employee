package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 职业类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbPosition {
    SUPERINTENDENT("负责人"),
    TECHNICIAN("专业技术人员"),
    FINANCIAL_STAFF("财务人员"),
    OFFICE_CLERK("办事人员"),
    PRODUCTION_OPERATOR("生产操作人员"),

    ;

    private String desc;

}
