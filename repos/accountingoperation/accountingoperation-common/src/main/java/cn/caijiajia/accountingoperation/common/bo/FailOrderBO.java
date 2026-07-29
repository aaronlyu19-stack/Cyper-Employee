package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FailOrderBO {

    private String stageOrderNo;

    private String auditStatus;

    private String mobile;

    private String customerName;

    private String bussinessType;

    private String lendBank;

    private String bankLendStatus;

    private String hbLendStatus;

    private Integer stage;

    private Integer principal;

    private Integer fee;

    private Date lendDate;

    private Date firstPlanRepaymentDate;

}
