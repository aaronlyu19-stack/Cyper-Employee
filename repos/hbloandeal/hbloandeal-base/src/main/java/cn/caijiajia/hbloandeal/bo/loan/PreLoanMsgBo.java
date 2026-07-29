package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanMsgTypeEnum;
import lombok.*;

/**
 * @author shehong
 * @date 2019/6/18
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanMsgBo {
    private PreLoanMsgTypeEnum preLoanMsgTypeEnum;

    private String serial;

    private String uid;
}
