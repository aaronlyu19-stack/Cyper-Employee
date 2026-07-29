package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预约线下还款迁移灰度
 * @author maxinyu
 */
@Getter
@AllArgsConstructor
public enum ReserveMigrateGrayEnum {

    TRUE("TRUE","全量调用"),
    FALSE("FALSE","不调用"),
    GRAY("GRAY","灰度调用"),
    ;

    private String key;
    private String desc;

}
