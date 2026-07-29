package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/13 13:33
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StageOrderBo {

    private String orderNo;

    private String uid;

    private String cardId;

    private Integer principle;

    private Integer stage;

    private String status;

    private BigDecimal feeRate;

    private BigDecimal cooperatorFeeRate;

    private BigDecimal interestRate;

    private BigDecimal cooperatorInterestRate;

    private BigDecimal lateFeeRate;

    private BigDecimal cooperatorLateFeeRate;

    private String exceedStatus;

    private String cutDayExceedStatus;

    private Integer exceedDay;

    private Date firstInterestDate;

    private Date createdAt;

    private Date updatedAt;

    private String transLogId;

    private String earlySettlement;

    private String contractNo;

    private String cusOrderNo;

    private String bank;

    private String accountNo;

    private String businessType;

    private Boolean refund;

    private String product;

    private String creationSerial;

    private String ext;

    private String channel;

    private BigDecimal annualFeeRate;
}
