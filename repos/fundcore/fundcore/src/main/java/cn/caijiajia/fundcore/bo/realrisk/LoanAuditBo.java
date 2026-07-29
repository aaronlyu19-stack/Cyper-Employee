package cn.caijiajia.fundcore.bo.realrisk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 黄士民
 * @date 2024/9/26 11:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanAuditBo {


    private Integer id;

    private String orderNo;

    private String uid;

    private String accountNo;

    private String name;

    private Integer availableLimit;

    private Integer amount;

    private Integer stage;

    private Date applyAt;

    private String innerBlk;

    private String reptileBlk;

    private String supplierBlk;

    private String actionUnusual;

    private String status;

    private String remark;

    private String cardNo;

    private String bankName;

    private String lendBank;

    private Integer customerLimit;

    private String mobile;

    private String businessType;

    private String firstLend;

    private Date createdAt;

    private Date updatedAt;

    private String deviceId;

    private Date loanAt;

    private String refuseReason;

    private String requestChannel;

    private String taskSerial;

    private String product;

    private String version;

    private String riskAuditStatus;

    private Date auditFinishAt;

    private String extInfo;
}

