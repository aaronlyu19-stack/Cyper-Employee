package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OverDueStatusEnum {

    N("同一天"),
    O("还款日小于当前时间-逾期"),
    U("还款日大于当前时间-结清"),;

    private String desc;

}
