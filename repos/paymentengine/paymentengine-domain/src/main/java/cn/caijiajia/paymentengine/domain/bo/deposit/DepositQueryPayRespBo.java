package cn.caijiajia.paymentengine.domain.bo.deposit;

import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/16 17:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositQueryPayRespBo {

    private String submitTradeNo;

    private DepositHandleStatusEnum handleStatus;

    private String handleDesc;

    private String applyNo;

    private Date handleTime;

    private String payDigest;
}
