package cn.caijiajia.channelcore.components.domain.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/11/22 18:17
 */
@Getter
@Setter
public class HBLendFile extends FileInfo{

    /**
     * '放款申请号',
     */
    private String lendSerial;

    /**
     * '小贷订单号',
     */
    private String loanNo;

    /**
     * '借款期数',
     */
    private String totalStage;

    /**
     * '放款成功时间',
     */
    private String loanDate;

    /**
     * '借款金额',
     */
    private String loanAmount;

    /**
     * '借款本金',
     */
    private String loanPrincipal;

    /**
     * '借款利息',
     */
    private String loanInterest;

    /**
     * '放款状态',
     */
    private String loanStatus;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

}
