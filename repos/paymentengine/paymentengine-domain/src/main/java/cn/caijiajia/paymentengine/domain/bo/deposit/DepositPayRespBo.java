package cn.caijiajia.paymentengine.domain.bo.deposit;

import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/16 19:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositPayRespBo {

    private PayTradeHandleStatus handleStatus;

    private String handleDesc;

    private String applyNo;
}
