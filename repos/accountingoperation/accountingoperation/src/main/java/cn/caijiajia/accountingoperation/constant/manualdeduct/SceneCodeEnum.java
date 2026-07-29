package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SceneCodeEnum {
    // 客服部门，该场景码，成功失败短信都不会被策略拦截
    usr_mdt("客户主动"),
    // 新人工扣款，如果是客户部门，场景码 = not_usr_mdt，发送失败短信，会被经营活动引擎策略拦截，不会最终发送短信到客户手机，
    // 发送成功短信，不会被经营活动引擎拦截
    not_usr_mdt("非客户主动"),
    not_usr_mdt_old("非客户主动_老人工扣款"),
    bth_mdt("批量");

    private String desc;
}
