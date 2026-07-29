package cn.caijiajia.accountingoperation.common.constants.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description: tag source
 * @Date:Create: in 2024/5/16 15:59
 */
@AllArgsConstructor
@Getter
public enum TagSourceEnum {
    THEMIS("贷后资处平台"),
    DEFAULT("默认");
    ;
    private String desc;
}
