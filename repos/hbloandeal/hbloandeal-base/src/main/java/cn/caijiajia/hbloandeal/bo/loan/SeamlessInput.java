package cn.caijiajia.hbloandeal.bo.loan;

import lombok.*;

/**
 * @author shehong
 * @date 2019/6/18
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeamlessInput {
    private String uid;
    //如果是大额贷，需传LARGE_LOAN
    private String bizType;
    private Integer principle;
    private Integer stage;
    private Boolean ttNoCredit;
    private Boolean preLoan;
}
