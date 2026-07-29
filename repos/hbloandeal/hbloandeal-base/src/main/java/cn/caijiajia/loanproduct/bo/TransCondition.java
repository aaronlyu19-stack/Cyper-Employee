package cn.caijiajia.loanproduct.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by qmac on 17/4/25.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransCondition {

    private String uid;

    private String transType;

    private String status;

    private String combineTransType;
}
