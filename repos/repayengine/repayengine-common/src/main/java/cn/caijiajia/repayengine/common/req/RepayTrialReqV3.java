package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lujie
 * @desc 还款试算接口请求报文，支持账期制和分期制,支持还款优惠券
 * @date 2020-12-15 14:20:16
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款试算V3请求")
public class RepayTrialReqV3 {

    @ApiModelProperty("场景码,暂只用于埋点日志")
    private String sceneCode;


    @ApiModelProperty(value = "用户id", required = true)
    @NotNull(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty(value = "请求方流⽔号", required = true)
    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "还款类型：账期制，分期制", required = true)
    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 因为当前分期制试算不支持按照"用户期望还款金额"（如最低还款额场景）试算，只能以分期全部结清为目标试算
     * 所以对于分期制试算该金额可以不上送；如上送，则服务端会校验该金额与分期待还金额的一致性
     *
     * 账期制度
     * */
    @ApiModelProperty(value = "还款金额,账期制必传;分期制可空,如非空需与分期待还总金额一致", required = true)
    @NotNull(message = "repayAmount 不能为空")
    private Integer repayAmount;
    /**
     * 分期制还款试算入参,repayCategory=STAGE-账单制,需要指定还款分期
     */
    @ApiModelProperty(value = "分期制还款试算入参,repayCategory=STAGE-分期制,需要指定还款分期")
    private List<RepayTrialReqV3.StageRepayTrial> stageRepayTrialList;
    /**
     * 账单制还款试算入参,repayCategory=BILL-账期制,不支持指定账期，按顺序入账
     */
    @ApiModelProperty(value = "账期制还款试算入参,repayCategory=BILL-账期制,不支持指定账期，按顺序入账")
    private List<RepayTrialReqV3.BillRepayTrial> billRepayTrialList;

    @ApiModelProperty("还款试算子类型,针对灵活还款订单添加该参数，理论上只有灵活还款订单该值有效")
    private String trialSubType;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "账期制还款试算入参")
    public static class BillRepayTrial {

        @ApiModelProperty(value = "账期号,账期制必传")
        @NotEmpty(message = "账期号必传")
        private String billNo;

        @ApiModelProperty(value = "账期金额,账期制必传")
        @NotEmpty(message = "账期金额必传")
        private Integer billAmount;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "分期制还款试算入参")
    public static class StageRepayTrial {

        @ApiModelProperty(value = "订单号")
        @NotNull(message = "stageOrderNo 不能为空")
        private String stageOrderNo;

        @ApiModelProperty(value = "分期号")
        @NotNull(message = "stagePlanNo 不能为空")
        private String stagePlanNo;

        @ApiModelProperty(value = "当期号")
        @NotEmpty(message = "stageNo 不能为空")
        private Integer stageNo;
    }

}
