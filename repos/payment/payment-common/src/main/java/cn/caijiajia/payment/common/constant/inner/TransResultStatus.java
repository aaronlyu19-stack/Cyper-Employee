/**
 *
 */
package cn.caijiajia.payment.common.constant.inner;

/**
 * @author gogogo
 *
 */
public enum TransResultStatus {
    SUCCESS,
    FAILED,
    /**
     * 状态流转 UNKNOWN -> FAILED or SUCCESS
     */
    UNKNOWN,
    NOT_FOUND,

    /**
     * 申请
     */
    APPLY,
    /**
     * 使用场景
     * 1.异步还款时订单状态；
     * 2.绑卡时发码成功状态；
     * 状态流转 INIT -> UNKNOWN -> FAILED or SUCCESS
     */
    INIT,
    /**
     * 和 INIT 平级--边界：受理成功
     * 使用场景：
     * 1.还享花合并出款，订单初始状态
     * 状态流转 CREATE -> UNKNOWN -> FAILED or SUCCESS
     *
     * 2.代收 bizflow 开始处理
     * 状态流转：CREATE -> PREPARE
     */
    CREATE,

    /**
     * 准备阶段--边界：bizflow 处理流程创建成功
     *
     * 1.代收有可用渠道，并开始轮训
     * CREATE -> PREPARE -> UNKNOWN -> FAILED or SUCCESS
     * 场景：代收无可用渠道
     * 2.CREATE -> PREPARE -> FAILED
     * 场景：代付新流程有可用渠道
     * 3.APPLY -> PREPARE -> UNKNOWN -> FAILED or SUCCESS
     */
    PREPARE,

    /**
     * 合并出款：边界：bizflow 输出代付方式为合并出款
     * 1.bizflow 输出代付方式为合并出款
     * PREPARE -> PREPARE_MERGE -> UNKNOWN -> FAILED or SUCCESS
     */
    PREPARE_MERGE,

    /**
     * 废弃状态，使用场景协议签约记录废弃
     * SUCCESS -> ABORTED
     */
    ABORTED,
}