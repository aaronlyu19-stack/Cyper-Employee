package cn.caijiajia.customercenter.operation.enums;

import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：审批日志类型
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum ApprovalTypeEnum {
    /**
     * 客户模板信息
     */
    CUSTOMER_TEMPLATE("客户模板信息", CustomerTemplateReq.class),

    ;
    private final String desc;
    private final Class<?> className;

}
