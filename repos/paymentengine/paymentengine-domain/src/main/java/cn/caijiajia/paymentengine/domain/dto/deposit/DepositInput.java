package cn.caijiajia.paymentengine.domain.dto.deposit;

import cn.caijiajia.paymentengine.common.enums.DepositTypeEnum;
import lombok.Data;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:12
 */
@Data
public class DepositInput {

    private String uid;

    private String bizSerial;

    private String bizCode;

    private DepositTypeEnum depositType;

    private String requestSource;

    private Long amount;

    private String extField;

    private String product;

    private String depositRemark;

    private String applyNo;

    private String partner;
}
