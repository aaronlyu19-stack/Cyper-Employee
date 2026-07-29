package cn.caijiajia.payment.domain.bo.signcontract;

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
public class GenerateContractNoOutput {

    /**
     * 协议号
     */
    private String contractNo;

}
