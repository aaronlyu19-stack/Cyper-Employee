package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RebuildFailOrderResp {

    private Integer id;

    private String workOrderNo;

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

    private String remark;
}
