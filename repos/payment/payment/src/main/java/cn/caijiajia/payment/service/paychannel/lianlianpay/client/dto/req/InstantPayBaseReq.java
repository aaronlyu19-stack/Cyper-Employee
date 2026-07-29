package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Data
public class InstantPayBaseReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @Length(max = 32, message = "bizSerial 的长度不符合要求")
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 发起时间
     */
    @NotNull(message = "submitTime 不能为空")
    private Date submitTime;

    /**
     * 交易金额
     * 取值范围为 1分 ~ 9999999900分
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 收款方银行账号
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    /**
     * 收款方姓名
     */
    @NotBlank(message = "accountName 不能为空")
    private String accountName;

}
