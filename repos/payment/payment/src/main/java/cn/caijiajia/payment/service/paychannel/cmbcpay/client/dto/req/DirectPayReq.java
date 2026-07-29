package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-07-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectPayReq {

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 交易金额
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 说明
     */
    @NotBlank(message = "remark 不能为空")
    private String remark;

    /**
     * 基础配置
     */
    @Valid
    @NotNull(message = "cmbcDirectPayConfig 不能为空")
    private CmbcDirectPayConfig cmbcDirectPayConfig;
}
