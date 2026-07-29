package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OfflineStageOderResp {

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
}
