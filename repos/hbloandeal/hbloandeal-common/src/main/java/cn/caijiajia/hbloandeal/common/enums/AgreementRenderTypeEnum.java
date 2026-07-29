package cn.caijiajia.hbloandeal.common.enums;

/**
 * 借款协议弹窗渲染类型（REQ-35108）
 * <p>
 * 前端据此选渲染路径，扩展替换一期只能两态的 {@code costDetailSwitch}：
 * <ul>
 *     <li>{@link #LEGACY}：未命中息费灰度，走原生强弹（{@code popContractBeanList}）；</li>
 *     <li>{@link #COMBINE}：一期融合弹窗，费用与协议同弹一步确认（{@code popContractBeanV2List}）；</li>
 *     <li>{@link #SEPARATE}：本期分区确认弹窗，费用/协议分区两步确认（{@code popContractBeanV3}）。</li>
 * </ul>
 *
 * @author huanghao
 * @date 2026/07/10
 */
public enum AgreementRenderTypeEnum {

    /**
     * 原生强弹协议（一期灰度未命中）
     */
    LEGACY,

    /**
     * 融合弹窗（一期息费明示，一步确认）
     */
    COMBINE,

    /**
     * 分区确认弹窗（本期新增，两步确认）
     */
    SEPARATE
}
