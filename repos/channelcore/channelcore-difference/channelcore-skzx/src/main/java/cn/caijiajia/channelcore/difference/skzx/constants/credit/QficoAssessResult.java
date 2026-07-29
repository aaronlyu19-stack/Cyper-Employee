package cn.caijiajia.channelcore.difference.skzx.constants.credit;

/**
 * <pre>
 * 信用分评估建议
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/23
 */
public enum QficoAssessResult {

    /**
     * 申请失败
     */
    F,
    /**
     * 评估中
     */
    P,
    /**
     * 评估取消
     */
    C,
    /**
     * 建议通过
     */
    S,
    /**
     * 建议拒绝
     */
    R,
    /**
     * 该申请号不存在（掉单）
     */
    U
}
