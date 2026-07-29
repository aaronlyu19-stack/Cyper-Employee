package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class SdRefundChargeUpSubmitReq {

    //退款金额
    @NotNull
    private int amount;

    //交易流水号
    @NotNull
    private String bizSerial;

    //转账的日期时间
    @NotNull
    private Date transDateTime;

    //银行卡号
    private String cardId;

    //操作人
    @NotNull
    private String operator;

    //摘要备注
    private String remark;

    //用户的uid
    private String uid;
}
