package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ArchiveStatusEnum
 * <p>
 * {描述}
 *
 * @author Chongming Zhou
 */
@Getter
@AllArgsConstructor
public enum ArchiveStatusEnum {

    INIT("初始化"),
    READY("可归档"),
    SUCCESS("归档成功"),
    FAILED("归档异常");

    private final String desc;

}
