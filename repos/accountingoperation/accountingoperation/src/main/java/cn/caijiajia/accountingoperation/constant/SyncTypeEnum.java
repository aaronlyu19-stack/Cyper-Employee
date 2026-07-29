package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/2/26 15:40
 */
@AllArgsConstructor
@Getter
public enum SyncTypeEnum {
    ALL("全部"),
    DAY("日期"),
    ;

    private String desc;
}
