package cn.caijiajia.accountingoperation.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class OfflineRepayWorkOrderDto {

    private Integer id;

    private String workOrderNo;

    private String customerNo;

    private String name;

    private Integer repayAmount;

    private Integer balanceAmount;

    private Date createdAt;

    private Date updatedAt;

    private String operator;

    private Date operateDate;

    private String auditor;

    private Date auditDate;

    private Date balanceDate;

    private String status;

    private String stagePlanNos;

    private String adjust;

    private String collectionAccount;

}