package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.req.account.QueryPayChannelAccountInfoReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetPayChannelAccountInfoInput {

    private String bizCode;

    public static GetPayChannelAccountInfoInput buildQueryPayChannelAccountInfoReq2This(QueryPayChannelAccountInfoReq queryPayChannelAccountInfoReq) {
        GetPayChannelAccountInfoInput getPayChannelAccountInfoInput = GetPayChannelAccountInfoInput.builder()
                .bizCode(queryPayChannelAccountInfoReq.getBizCode())
                .build();

        return getPayChannelAccountInfoInput;
    }
}
