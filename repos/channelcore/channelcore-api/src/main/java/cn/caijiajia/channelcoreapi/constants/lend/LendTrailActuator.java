package cn.caijiajia.channelcoreapi.constants.lend;

/**
 * <pre>
 * 借款试算执行器
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/9/17
 */
public enum LendTrailActuator {

    /**
     * 通过LE执行
     */
    BY_LE,
    /**
     * 通过自身执行,直接调用feecalculator
     */
    BY_SELF
}
