package cn.caijiajia.channelcore.components.domain.file;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description: 代偿文件
 * @Date:Create: in 2024/11/22 18:17
 */
@Getter
@Setter
public class HBCompositeFile extends FileInfo{


    /**
     * '小贷订单号',
     */
    private String loanNo;

    /**
     * '代偿期数',
     */
    private String marginStage;

    /**
     * '代偿时间',
     */
    private String repayDate;

    /**
     * '代偿金额',
     */
    private String marginAmount;

    /**
     * '代偿本金',
     */
    private String marginPrincipal;

    /**
     * '代偿利息',
     */
    private String marginInterest;

    /**
     * '代偿罚息',
     */
    private String marginPen;


    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

}
