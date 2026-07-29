package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 事件类型
 *
 * @author 付晓飞
 * @date 2024/12/12 10:59
 */
@Getter
public enum CustomerEventType {

    PRE_CREATE("客户预创建"),
    CREATE("客户创建"),
    REAPPLY("客户重新进件"),
    CHANGE_INFO("除证件信息外其他个人信息变更"),
    REALNAME("客户实名"),
    REALNAME_REJECTED("客户实名被拒"),
    CLOSE("客户注销"),
    BLOCKED("客户管制"),
    ACTIVE("客户取消管制"),
    CHANGE_MOBILE("手机号变更"),
    CHANGE_CERTIFICATE("证件影像变更"),
    CHANGE_CONTACT("联系人变更"),

    ;

    CustomerEventType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;



}
