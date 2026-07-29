package cn.caijiajia.channelcore.difference.bairong.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 百融二次绑卡阶段
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/20
 */
@Getter
@AllArgsConstructor
public enum BairongBindCardStage {

    /**
     * 借款
     */
    LEND(1),
    /**
     * 借款
     */
    REPAY(2);

    private final Integer stage;
}
