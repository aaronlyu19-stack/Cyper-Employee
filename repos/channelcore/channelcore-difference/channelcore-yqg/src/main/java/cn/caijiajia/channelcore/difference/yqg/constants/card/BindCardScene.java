package cn.caijiajia.channelcore.difference.yqg.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;


/**
 * <pre>
 * 绑卡场景
 * 1：借款
 * 2：还款
 * 3：授信
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum BindCardScene {
    /**
     * 借款
     */
    LEND(1),
    /**
     * 还款
     */
    REPAY(2),
    ;
    private final Integer code;

    public static BindCardScene valueFrom(Integer code) {
        return Arrays.stream(BindCardScene.values())
                .filter(scene -> scene.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
