package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款工具检查请求")
public class RepayToolCheckReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty(name = "订单种类")
    private RepayCategory repayCategory;

    @ApiModelProperty("账期号列表，支持多账期还款，账期制必传")
    private List<String> billNoList;

    @Valid
    @ApiModelProperty("借款订单信息列表")
    private List<StageOrderInfo> stageOrderInfoList;

    @ApiModelProperty("流水号，用于埋点日志")
    private String bizSerial;
    @ApiModelProperty("场景码，用于埋点日志")
    private String sceneCode;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "借款订单信息")
    public static class StageOrderInfo {

        @NotBlank(message = "orderNo 不能为空")
        @ApiModelProperty("借款订单号")
        private String orderNo;

        @NotBlank(message = "assetBank 不能为空")
        @ApiModelProperty("资方")
        private String assetBank;

        @NotBlank(message = "assetId 不能为空")
        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("本次还款分期号列表")
        private List<String> stagePlanNo;
    }
}
