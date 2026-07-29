package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/6/4.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeLogReq {

    private String bizNo;

    private String bizType;


}
