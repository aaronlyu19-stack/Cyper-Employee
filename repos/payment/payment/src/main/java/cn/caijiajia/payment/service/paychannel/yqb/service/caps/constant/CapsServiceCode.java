package cn.caijiajia.payment.service.paychannel.yqb.service.caps.constant;

/**
 * Caps 服务码
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
public interface CapsServiceCode {
    /**
     * 域账号注册
     */
    String ACCOUNT_SIGN_UP = "R0568";
    /**
     * 根据会员号查询绑卡信息（域账号）
     */
    String BANK_CARD_INFO = "R0622";
    /**
     * 还款请求
     */
    String REPAY_SUBMIT = "R0926";
    /**
     * 还款结果查询
     */
    String REPAY_RESULT = "R0927";
    /**
     * 系统垫资余额查询
     */
    String SYSTEM_PREPAY_AMOUNT = "R0872";
    /**
     * 商户余额查询
     */
    String SYSTEM_MERCHANT_AMOUNT = "R0332";
}
