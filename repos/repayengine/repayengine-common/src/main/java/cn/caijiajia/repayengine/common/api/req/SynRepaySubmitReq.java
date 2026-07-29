package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 同步还款接口请求
 *
 * @author: wuqingwu
 * @create: 2025/06/10 15:17
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交请求")
public class SynRepaySubmitReq {

    /**
     * 请求流水号，唯一
     */
    @ApiModelProperty("请求流水号")
    @NotBlank(message = "请求流水号不能为空")
    private String bizSerial;
    /**
     * 用户标识
     */
    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    @NotNull(message = "还款金额不能为空")
    private Integer repayAmount;
    /**
     * 还款分期明细
     */
    @ApiModelProperty("还款分期明细")
    @NotNull(message = "还款分期明细不能为空")
    private List<StagePlanItem> stagePlanItemList;

    @NotNull(message = "repayWay 不能为空")
    @ApiModelProperty("还款方式")
    private RepayWay repayWay;
    /**
     * 请求来源
     */
    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;


    /**
     * 是否恢复额度
     */
    @ApiModelProperty("是否恢复额度")
    @NotNull(message = "是否恢复额度不能为空")
    private Boolean recoverLimit = Boolean.TRUE;


    @ApiModelProperty("扩展信息")
    private Map<String,String> extInfoMap;

    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanItem {
        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        @NotBlank(message = "订单号不能为空")
        private String stageOrderNo;

        /**
         * 订单号
         */
        @ApiModelProperty("订单所属产品")
        @NotBlank(message = "所属产品不能为空")
        private String productCd;
        /**
         * 金额
         */
        @ApiModelProperty("总金额")
        @NotNull(message = "总金额不能为空")
        private Integer amount;

        @ApiModelProperty("本次还款本金")
        private Integer repayPrincipal;
        @ApiModelProperty("本次还款利息")
        private Integer repayInterest;
        @ApiModelProperty("本次还款担保费")
        private Integer repayGuaranteeFee;
        @ApiModelProperty("本次还款罚息")
        private Integer repayPen;
        @ApiModelProperty("本次还款提前结清手续费")
        private Integer repayPreFee;
    }

}
