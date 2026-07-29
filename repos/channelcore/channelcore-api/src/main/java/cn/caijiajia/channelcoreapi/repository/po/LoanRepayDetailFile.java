package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 还款明细对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "loan_repay_detail_file")
public class LoanRepayDetailFile {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 还款方式
     */
    private String deductType;
    /**
     * 还款场景
     */
    private String repayScene;    
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 还款时间
     */
    private LocalDateTime repayTime;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 还款本金
     */
    private Integer repayPrin;
    /**
     * 还款利息
     */
    private Integer repayInt;
    /**
     * 还款保费
     */
    private Integer repayGuarfee;
    /**
     * 还款罚息
     */
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    private Integer repayPreFee;
    /**
     * 是否代偿标记(N:否,Y:是)
     */
    private String isCompensate;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 文件行号
     */
    private Integer lineNo;
    /**
     * 业务状态码
     */
    private String code;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 最后更新时间
     */
    private LocalDateTime updatedAt;
}
