package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * @author shehong
 * @date 2020-03-11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnionLoanDetail {

    private UnionLoanInsureDetail insureDetail;

    private String unionLoanDesc;
}
