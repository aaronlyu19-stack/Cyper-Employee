package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 查询资方权益订单信息
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundEquityOrderInfoBo implements IBaseResult{

    @Override
    public StatusEnum getStatus() {
        return null;
    }

    @Override
    public void setStatus(StatusEnum status) {

    }

    @Override
    public String getRetCode() {
        return null;
    }

    @Override
    public void setRetCode(String retCode) {

    }

    @Override
    public String getRetMsg() {
        return null;
    }

    @Override
    public void setRetMsg(String retMsg) {

    }

    /**
     * 处理结果代码
     */
    private String code;
    /**
     * 申请流水号
     */
    private String transSerialNo;
    /**
     * 权益订单号
     */
    private String equityNo;
    /**
     * 权益状态
     */
    private String equityStatus;
    /**
     * 权益名称
     */
    private String equityName;
    /**
     * 权益金额
     */
    private Integer equityAmount;
    /**
     * 权益面值
     */
    private Integer equityParValue;
    /**
     * 权益个数
     */
    private Integer equityNumber;
    /**
     * 权益供应商简称
     */
    private String equitySupplierAbbreviation;
    /**
     * 权益供应商全称
     */
    private String equitySupplierFullName;
    /**
     * 权益供应商客服电话
     */
    private String equitySupplierCustomerServiceLine;
    /**
     * 权益行权 H5地址
     */
    private String useEquityUrl;
    /**
     *权益开始时间
     */
    private String equityStartTime;
    /**
     *权益结束时间
     */
    private String equityEndTime;
    /**
     *权益协议
     */
    private List<FundEquityOrderInfoBo.ContractInfo> contractInfoList;
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContractInfo {

        @ApiModelProperty("协议链接")
        private String url;

        @ApiModelProperty("协议名称")
        private String contractName;
    }

    /**
     * 权益订单状态
     */
    private String equityOrderStatus;

    /**
     * 权益收取总期数
     */
    private Integer totalStage;

    @ApiModelProperty("权益分期计划")
    private List<FundEquityOrderInfoBo.EquityPlanInfo> equityPlanInfoList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquityPlanInfo {

        /**
         * 权益分期状态
         */
        private String stageStatus;
        /**
         * 期次
         */
        private Integer stageNo;

        /**
         * 应还日
         */
        private String repayDate;

        /**
         * 实际还款时间
         */
        private String repaidTime;

        /**
         * 退款时间
         */
        private String refundTime;

        /**
         * 应还金额
         */
        private Integer dueAmount;

        /**
         * 实还金额
         */
        private Integer repaidAmount;
        /**
         * 退款金额
         */
        private Integer refundAmount;

    }
}