package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-07-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CmbcDirectPayConfig {

    /**
     * 登录用户名
     */
    @NotBlank(message = "loginName 不能为空")
    private String loginName;

    /**
     * 付方账号
     */
    @NotBlank(message = "debitAccount 不能为空")
    private String debitAccount;

    /**
     * 付方开户地区代码
     */
    @NotBlank(message = "debitBank 不能为空")
    private String debitBank;

    /**
     * 收方账号
     */
    @NotBlank(message = "receiveAccount 不能为空")
    private String receiveAccount;

    /**
     * 收方账户名
     */
    @NotBlank(message = "receiveAccountName 不能为空")
    private String receiveAccountName;

    /**
     * 收方开户行
     */
    @NotBlank(message = "receiveBankName 不能为空")
    private String receiveBankName;

    /**
     * 收方开户行地址
     */
    @NotBlank(message = "receiveBankAddress 不能为空")
    private String receiveBankAddress;

    /**
     * 收方行号
     */
    @NotBlank(message = "receiveBankNo 不能为空")
    private String receiveBankNo;
}
