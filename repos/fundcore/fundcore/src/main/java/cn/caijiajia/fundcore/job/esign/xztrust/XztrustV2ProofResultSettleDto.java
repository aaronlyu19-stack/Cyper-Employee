package cn.caijiajia.fundcore.job.esign.xztrust;

import lombok.*;

/**
 * @author liuhai
 * @Date : 2024/1/31
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class XztrustV2ProofResultSettleDto {
    private String projNo;
    private String loanReqNo;
    private String loanPactNo;
    private String result;
    private String resultMsg;
}
