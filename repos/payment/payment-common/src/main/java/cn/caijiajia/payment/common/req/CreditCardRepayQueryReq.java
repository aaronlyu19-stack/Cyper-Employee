package cn.caijiajia.payment.common.req;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author Chongming Zhou
 * @date 2018/10/26
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayQueryReq {

    @NotBlank
    private String bizSerial;
}
