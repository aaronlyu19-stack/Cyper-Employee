package cn.caijiajia.accountingoperation.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RefundChargeUpQueryReq {
    @NotBlank
    private String refundNo;
}
