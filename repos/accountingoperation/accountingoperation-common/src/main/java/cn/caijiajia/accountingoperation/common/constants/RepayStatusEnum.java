package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结清状态
 * create date: 2020/11/6
 * @author yuzhimin
 */
@Getter
@AllArgsConstructor
public enum  RepayStatusEnum {

    NORMAL("正常结清"),SETTLE("提前结清"),DELAY("逾期结清");

    @Getter
    private String desc;
}
