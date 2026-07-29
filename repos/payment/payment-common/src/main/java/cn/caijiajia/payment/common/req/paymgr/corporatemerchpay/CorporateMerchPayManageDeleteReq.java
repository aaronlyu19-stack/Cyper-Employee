package cn.caijiajia.payment.common.req.paymgr.corporatemerchpay;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Data
public class CorporateMerchPayManageDeleteReq {

    /**
     * 唯一标识
     */
    @NotBlank(message = "id 不能为空")
    private String id;

    /**
     * 操作人
     */
    @NotBlank(message = "操作人不能为空")
    private String operator;
}
