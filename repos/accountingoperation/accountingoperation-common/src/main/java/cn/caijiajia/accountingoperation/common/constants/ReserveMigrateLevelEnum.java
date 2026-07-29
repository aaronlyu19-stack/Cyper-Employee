package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预约线下还款迁移阶段
 * @author maxinyu
 */
@Getter
@AllArgsConstructor
public enum ReserveMigrateLevelEnum {

    DOUBLE("DOUBLE","第一阶段,双写"),
    SINGLE("SINGLE","第二阶段,单写"),
    OPEN("OPEN","全开"),
    ;

    private String key;
    private String desc;

}
