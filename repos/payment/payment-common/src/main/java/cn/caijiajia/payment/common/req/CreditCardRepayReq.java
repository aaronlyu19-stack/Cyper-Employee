package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Created by chencheng on 2017/10/20.
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayReq {

    @NotBlank
    private String uid;

    @NotBlank
    private String name;

    @NotBlank
    private String mobile;

    @NotBlank
    private String certificateType;

    @NotBlank
    private String certificateNo;

    @NotBlank
    private String creditCardNo;

    @NotBlank
    private String debitCardNo;

    @NotNull
    private Integer amount;

    @NotBlank
    private String bizSerial;

    private String memo;

    @NotNull
    private CreditCardPayChannel channel;
}
