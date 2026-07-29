package cn.caijiajia.paymentengine.domain.bo.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/18 16:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositProcessRespBo {

    private String handleStatus;

    private String handleSubStatus;

    private String handleDesc;

    private String applyNo;

    private String processCode;

}
