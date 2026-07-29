package cn.caijiajia.paymentengine.domain.bo.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/17 20:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositExtFieldBo {

    private String subDepositStatus;

    private String handleStatus;

    private String handleDesc;

    private String applyNo;

    private String payDigest;

}
