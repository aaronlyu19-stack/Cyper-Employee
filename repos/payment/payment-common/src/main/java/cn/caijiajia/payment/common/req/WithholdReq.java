package cn.caijiajia.payment.common.req;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;

/**
 * Created by chencheng on 2017/10/16.
 * 代扣请求bean
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class WithholdReq {

    @NotBlank
    private String uid;

    @NotNull
    private Integer amount;     //代扣金额

    private ArrayList<Integer> shareAmounts;     //分账金额,非必填，按分账配置的顺序传，
                                                // 如配置了有A、B两个账户，代扣金额为100，A账户分账40，B账户分账30，则对应的顺序[40,30]，剩余的金额到主账户

    @NotBlank
    private String bizCode;     //业务类型（主要用于区分放款渠道）

    @NotBlank
    private String cardNo;      //卡号

    @NotNull
    private String cardType;    //卡类型

    @NotBlank
    private String certificateNo;   //证件号

    private String certificateType; //证件类型

    private String bizSerial;       //代扣序列号，一次代扣唯一

    @NotBlank
    private String name;        //姓名

    private String channel;     //渠道，如传渠道，则走这个固定的渠道
}
