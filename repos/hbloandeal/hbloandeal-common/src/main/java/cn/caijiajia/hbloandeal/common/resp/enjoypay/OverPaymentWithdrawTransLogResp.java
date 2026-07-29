package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverPaymentWithdrawTransLogResp {

    public List<WithdrawTransLog> translogList;

}
