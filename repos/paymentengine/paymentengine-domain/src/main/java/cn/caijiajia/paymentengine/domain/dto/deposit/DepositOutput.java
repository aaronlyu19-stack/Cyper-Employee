package cn.caijiajia.paymentengine.domain.dto.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositOutput {

    private String applyNo;

    private String handleStatus;

    private String handleDesc;
}
