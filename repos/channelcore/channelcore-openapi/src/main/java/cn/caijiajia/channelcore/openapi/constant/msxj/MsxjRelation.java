package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 关系
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjRelation {

    RELATION_RF01("RF01","配偶"),
    RELATION_RF02("RF02","父亲"),
    RELATION_RF03("RF03","母亲"),
    RELATION_RF04("RF04","兄弟"),
    RELATION_RF05("RF05","姐妹"),
    RELATION_RF06("RF06","子女"),
    RELATION_R002("R002","同学"),
    RELATION_R003("R003","同事"),
    RELATION_R004("R004","朋友"),
    RELATION_R005("R005","其他");

    private final String code;
    private final String msg;
}
