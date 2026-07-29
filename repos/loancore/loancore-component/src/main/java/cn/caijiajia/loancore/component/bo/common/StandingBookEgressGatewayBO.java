package cn.caijiajia.loancore.component.bo.common;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class StandingBookEgressGatewayBO {
    private String egressAlias;
    private String sendLoanCodePath;
    private String sendLoanEventPath;
}
