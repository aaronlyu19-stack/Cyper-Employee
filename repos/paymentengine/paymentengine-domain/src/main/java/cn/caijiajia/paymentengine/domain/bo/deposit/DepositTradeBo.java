package cn.caijiajia.paymentengine.domain.bo.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 14:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositTradeBo {

    private Long id;

    private String uid;

    private String bizSerial;

    private String applyNo;

    private String handleStatus;

    private String handleDesc;

    private String extField;

    private Long amount;

    private Date handleTime;

    private String bizCode;

    private String subBizCode;

    private String requestSource;

    private String depositType;

    private String product;

    private String depositRemark;

    private String assetBank;
}
