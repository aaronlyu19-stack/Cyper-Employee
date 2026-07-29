package cn.caijiajia.payment.common.resp;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by chencheng on 2017/10/20.
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayResp {



    private Integer code;   //	交易返回码	number
    private String merchSerial; //	第三方交易流水号	string	向第三方请求的流水号
    private String message; //	交易返回话术	string
    private String status;  //	交易状态	string	SUCCESS("成功"), FAILED("失败"),UNKNOWN("未知");
    private String transSerial; //	payment交易唯一流水号	string
}
