package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 实时付款的付款申请「对公」
 *
 * @author liMingLiang
 * @date 2019/8/29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class InstantPayToCorporateReq extends InstantPayBaseReq {

    /**
     * 银行编码
     */
    @NotBlank(message = "bankCode 不能为空")
    private String bankCode;

    /**
     * 开户行所在省市编码
     */
    @NotBlank(message = "cityCode 不能为空")
    private String cityCode;

    /**
     * 开户支行名称
     */
    @NotBlank(message = "branchBankName 不能为空")
    private String branchBankName;

    /**
     * 用途
     */
    private String purpose;
}
