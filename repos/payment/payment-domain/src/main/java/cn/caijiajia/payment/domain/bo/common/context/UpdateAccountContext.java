package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.Indicator;
import lombok.*;

/**
 * 更新账户
 *
 * @author: wuqingwu
 * @create: 2025/08/27 13:53
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateAccountContext {

    private String bizSerial;
    private String accountId;
    private String workOrderNo;


    /**
     * 银行卡更改状态
     *
     */
    private AccountStatus bankUpdateStatus;

}
