package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AutoChargeUpOnlineReq {

    //转账的日期时间
    private Date transDateTime;

    //转账金额
    private int transAmount;

    //银行流水号
    private String bankSerial;

    //账号id
    private String cardId;

    //渠道
    private String channel;

    //操作人
    private String operator;

    //摘要备注
    private String remark;

    //用户的uid
    private String uid;

    //商户号
    private String merchId;
}
