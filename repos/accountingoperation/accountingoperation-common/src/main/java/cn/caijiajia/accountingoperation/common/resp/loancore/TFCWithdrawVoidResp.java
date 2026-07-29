package cn.caijiajia.accountingoperation.common.resp.loancore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TFCWithdrawVoidResp {

    private List<TFCWithdrawVoidRespBo> billNoList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TFCWithdrawVoidRespBo {
        private String billNo;

        private String exTxnSeq;

        private String successInd;


    }
}