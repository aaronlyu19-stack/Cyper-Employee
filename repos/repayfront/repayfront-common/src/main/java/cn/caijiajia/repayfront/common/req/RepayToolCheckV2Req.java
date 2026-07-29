package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/06/07 09:49
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款工具检查请求v2")
public class RepayToolCheckV2Req {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotNull(message = "还款金额不能为空")
    @ApiModelProperty("还款总金额")
    private Integer repayAmount;

    @NotBlank(message = "还款渠道来源不能为空")
    @ApiModelProperty("还款渠道来源")
    private String repayResource;

    @ApiModelProperty("上一次还款失败描述")
    private String failedMsg;

    @ApiModelProperty("上一次还款失败code")
    private String failedCode;

    @ApiModelProperty("强要求支持得支付方式列表,该列表内支付方式必须输出支持")
    private List<String> supportPayTypeList;

    @ApiModelProperty("还款入口")
    private String repayEntrance;

    @ApiModelProperty("可用卡数量")
    private Integer usableCardNum;

    @ApiModelProperty(name = "订单种类")
    private RepayCategory repayCategory;

    @ApiModelProperty("账期号列表，支持多账期还款，账期制必传")
    private List<String> billNoList;

    @ApiModelProperty("app版本号")
    private String appVersion;

    @ApiModelProperty("离线包版本号")
    private String offlinePackageVersion;

    @ApiModelProperty("app型号")
    private String appModel;

    @Valid
    @ApiModelProperty("订单信息列表")
    private List<RepayToolCheckV2Req.StageOrderInfo> stageOrderInfoList;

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
