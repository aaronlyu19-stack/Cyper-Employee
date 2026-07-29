package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UsrpayReconciliationInfoResp {

    private String id;

    private Date reconciliationDate;

    private Integer totalCount;

    private BigDecimal totalAmount;

    private Integer succeedCount;

    private BigDecimal succeedAmount;

    private Integer failCount;

    private BigDecimal failAmount;

    private Date createdAt;

    private String channel;

    private String merchId;

    private String merchType;

    private BigDecimal fileAmount;

    private Integer fileCount;

    private BigDecimal recordedAmount;

    private Integer recordedCount;

    private BigDecimal dif1Amount;

    private Integer dif1Count;

    private BigDecimal dif2Amount;

    private Integer dif2Count;

    private BigDecimal tradeAmount;

    private Integer tradeCount;

    private Date merchDate;

    private String merchIdMemo;

}
