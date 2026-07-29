package cn.caijiajia.fundcore.feign.loan.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by heshuyuan on 17/5/17.
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StageOrderDto {
    private String orderNo;
    private String accountNo;
    private String uid;
    private String businessType;
    private String status;
    private String bank;
    private Integer exceedDay;
    private Integer principle;
    private Integer stage;
    private BigDecimal feeRate;
    private Date createdAt;
    private String exceedStatus;
    private Date firstInterestDate;
    private String creationSerial;
    private String cusOrderNo;
}
