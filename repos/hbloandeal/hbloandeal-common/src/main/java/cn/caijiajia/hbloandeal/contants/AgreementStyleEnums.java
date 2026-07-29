package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 协议弹出样式
 *
 * @author: 黄昊
 * @date: 2025/5/29 9:52 AM
 */
@Getter
public enum AgreementStyleEnums {
    popup("底部弹窗"),
    dialog("居中弹窗");

    String desc;

    AgreementStyleEnums(String desc) {
        this.desc = desc;
    }
}
