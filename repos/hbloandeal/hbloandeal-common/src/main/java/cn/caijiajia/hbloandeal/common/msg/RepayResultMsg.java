package cn.caijiajia.hbloandeal.common.msg;

import lombok.*;

/**
 * @author shehong
 * @date 2019/12/27
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultMsg {

    private String uid;

    private String repayStatus;

    private String repayLogId;

    private String repayCardId;
}
