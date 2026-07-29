package cn.caijiajia.hbloandeal.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-08-05 11:12
 * @Description:
 */
@AllArgsConstructor
@Getter
public enum LightPreLoanPromptEnum {
    NOT_BT_USER("不是余额代偿用户"),
    REPEAT_LEND_ORDER("不能重复提交借款"),
    NOT_ROUTE_ASSET("没有路由到资方"),
    NEED_SUPPLY_INFO("需要补充资料");

    private String desc;

}
