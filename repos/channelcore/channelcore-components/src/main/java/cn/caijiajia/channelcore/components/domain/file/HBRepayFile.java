package cn.caijiajia.channelcore.components.domain.file;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/11/22 18:17
 */
@Getter
@Setter
public class HBRepayFile extends FileInfo{

    /**
     * '放款申请号',
     */
    private String repaySerial;

    /**
     * '小贷订单号',
     */
    private String loanNo;

    /**
     * '还款方式',
     */
    private String repayMode;

    /**
     * '还款期数',
     */
    private String repayStage;

    /**
     * '还款成功时间',
     */
    private String repaySucDate;

    /**
     * '实还金额',
     */
    private String repayAmount;

    /**
     * '实还本金',
     */
    private String repayPrincipal;

    /**
     * '实还利息',
     */
    private String repayInterest;
    /**
     * '实还罚息',
     */
    private String repayPen;

    /**
     * '放款状态',
     */
    private String repayStatus;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;
}
