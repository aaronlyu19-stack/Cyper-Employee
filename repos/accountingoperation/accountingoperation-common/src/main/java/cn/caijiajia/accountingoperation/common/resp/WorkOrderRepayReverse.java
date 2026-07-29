package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Name: WorkOrderRepayReverse<br>
 * Date: 2018/5/30<br>
 * Time: 下午4:22<br>
 *
 * @author yaocheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderRepayReverse {


    private String reverseRemark;

    private String rejectReason;
    private Integer id;

    private String workOrderNo;

    private String workOrderType;

    private String mobile;

    private String customerNo;

    private String customerName;

    private String tcCode;

    private Date tradeDate;

    private Date incomeDate;

    private String stagePlanNo;

    private String incomeSerial;

    private Integer amount;

    private String bank;

    private String tradeType;


    private String status;


    private String deductType;


    private String direction;


    private String reverseReason;


    private String operator;


    private Date operateDate;


    private String auditor;


    private Date auditDate;


    private String rsv;


    private Date createdAt;


    private Date updatedAt;
    private Long accountTradeId;

    private String type;

    /**
     * 附件信息
     */
    private List<AttachmentBo> attachmentBos;

}
