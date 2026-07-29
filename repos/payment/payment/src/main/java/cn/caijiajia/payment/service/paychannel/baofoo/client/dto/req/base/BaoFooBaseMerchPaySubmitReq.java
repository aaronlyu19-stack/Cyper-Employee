package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.base;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
public class BaoFooBaseMerchPaySubmitReq {

    /**
     * 商户号
     */
    @NotBlank(message = "商户号 不能为空")
    private String merchantId;

    /**
     * 扣款订单号
     */
    @NotBlank(message = "交易流水号「订单号」不能为空")
    private String bizSerial;

    /**
     * 金额
     */
    @NotNull(message = "交易金额 不能为空")
    private Long amount;

    /**
     * 账户名
     */
    @NotBlank(message = "账户名 不能为空")
    private String accountName;

    /**
     * 银行账号
     */
    @NotBlank(message = "银行账号 不能为空")
    private String accountNo;

    /**
     * 收款人银行名称
     * <p>
     * 传值参考：代付支持银行列表20190429.xlsx
     */
    @NotBlank(message = "银行名称 不能为空")
    private String bankName;
}
