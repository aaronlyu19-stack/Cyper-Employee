package cn.caijiajia.hbloandeal.bo.constant.signcard;

/**
 * @author liMingLiang
 * @date 2018/11/9
 * @description 协议支付动码发送及验证使用场景
 */
public enum VCodeSceneCode {
    /**
     * 新添加储蓄卡
     */
    BIND_DEBIT_CARD,
    /**
     * 特定资方切换使用的储蓄卡，或特定资方设置默认储蓄卡
     */
    SWITCH_DEBIT_CARD,
    /**
     * 借款动码验证
     */
    LEND,
    /**
     * 还款动码验证
     */
    REPAY,
    /**
     * 储蓄卡未签订协议支付时，补签订协议支付
     */
    SIGN_DEBIT_CARD,

    /**
     * 仅使用vcode验证动码
     */
    SEND_VCODE,

    /**
     * 仅使用vcode验证动码
     */
    LEND_NEW,
    /**
     * 借款提交
     */
    LEND_SUBMIT,
    /**
     * 七日待还，触发重新签约
     */
    MY_BILL,
    /**
     * H5API绑卡
     */
    H5_BIND_DEBIT_CARD,
    /**
     * H5API借款
     */
    H5_API_LEND,
    /**
     * H5API还款
     */
    H5_API_REPAY,
    /**
     * H5API设置代扣账户
     */
    H5_API_SET_DEFAULT_CARD,

    /**
     * 重签约
     */
    RE_SIGN,

    /**
     * 重新与资方绑卡
     */
    RE_BIND
}
