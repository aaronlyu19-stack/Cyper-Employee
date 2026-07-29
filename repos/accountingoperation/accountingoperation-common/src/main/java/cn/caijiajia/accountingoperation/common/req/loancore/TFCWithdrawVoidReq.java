package cn.caijiajia.accountingoperation.common.req.loancore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TFCWithdrawVoidReq {

    private List<TFCWithdrawVoid> billNoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TFCWithdrawVoid {
        private String billNo;

        private String exTxnSeq;


    }
}