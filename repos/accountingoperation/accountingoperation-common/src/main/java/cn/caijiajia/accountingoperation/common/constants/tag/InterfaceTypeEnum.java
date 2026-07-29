package cn.caijiajia.accountingoperation.common.constants.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 标签接口类型
 */
@AllArgsConstructor
@Getter
public enum InterfaceTypeEnum {

    SYNC("同步接口", TagRequestTypeEnum.INTERFACE_SYNC),
    ASYNC("异步接口", TagRequestTypeEnum.INTERFACE_ASYNC);
    ;
    private final String desc;
    private final TagRequestTypeEnum tagRequestTypeEnum;
}
