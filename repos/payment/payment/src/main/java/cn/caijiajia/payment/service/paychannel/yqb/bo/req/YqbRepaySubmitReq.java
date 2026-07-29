package cn.caijiajia.payment.service.paychannel.yqb.bo.req;

import lombok.Data;

/**
 * 平安壹钱包信用卡还款提交
 *
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
public class YqbRepaySubmitReq {
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 信用卡号
     */
    private String creditCardNo;
    /**
     * 信用卡用户姓名
     */
    private String userName;
    /**
     * 用户信用卡实际还款金额「单位分」
     */
    private long repayAmount;

    /**
     * 营销补贴金额，包括优惠券金额等「单位分」
     */
    private long discountAmount;
    /**
     * 向用户收取的手续费金额「单位分」
     */
    private long feeAmount;
    /**
     * 平安付会员号
     */
    private String yqbCustomerId;
    /**
     * 平安付已绑卡Id
     */
    private String yqbBindCardId;
}
