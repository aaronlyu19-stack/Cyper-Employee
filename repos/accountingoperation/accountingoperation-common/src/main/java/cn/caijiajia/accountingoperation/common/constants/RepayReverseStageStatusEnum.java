package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * create date: 2020/11/9
 *
 * @author yuzhimin
 */
@AllArgsConstructor
public enum RepayReverseStageStatusEnum {
    ACTUAL_COMPENSATE("已代偿"),ACTUAL_BENEFIT("已分润");

    @Getter
    private String desc;
}
