package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 马上消费结算文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class MsxjSettlementFile extends FileInfo {

    /**
     * 合作方编码
     */
    private String partnerCode = "DC_HB";
    /**
     * 用户标识
     */
    private String uniqueId;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 提现流水号
     */
    private String loanNo;
    /**
     * 放款金额
     */
    private BigDecimal loanAmt;
    /**
     * 放款时间
     */
    private String loanDate;
    /**
     * 是否首贷
     * 是1；否0；
     */
    private int firstLoan;
    /**
     * 结算比例
     */
    private String settlementRatio;
    /**
     * 结算金额
     */
    private BigDecimal settlementAmt;

}
