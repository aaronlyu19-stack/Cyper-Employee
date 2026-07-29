package cn.caijiajia.accountingoperation.domain;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 开票校验记录
 * 对应表: invoice_check_record
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "invoice_check_record")
public class InvoiceCheckRecord {

    @Id
    private Long id;

    /**
     * 业务流水号（同批次订单共享）
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 校验结果: NORMAL/CHECK_NOT_PASS/REFUNDING/REFUND_SUCCESS/REFUND_FAILED
     */
    private String checkResult;

    /**
     * 拦截错误编码
     */
    private String interceptCode;

    /**
     * 备注
     */
    private String remark;

    /**
     * 退款金额（分）
     */
    private Integer refundAmount;

    /**
     * 退款流水号
     */
    private String refundSerNo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
