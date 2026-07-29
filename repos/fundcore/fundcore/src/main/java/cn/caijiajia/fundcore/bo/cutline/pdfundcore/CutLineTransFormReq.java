package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huangshimin on 2023-05-18.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "断直连交易请求参数")
public class CutLineTransFormReq {

    @ApiModelProperty("资方")
    private String fund;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("用户 ID")
    private String uid;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("交易类型 CREDIT_APPLY(授信) LEND_APPLY(放款) LIMIT_APPLY(额度)")
    private String transType;

    @ApiModelProperty("交易流水号")
    private String transSerialNo;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("请求金额")
    private Integer amount;

    @ApiModelProperty("扩展字段")
    private JSONObject extField;

    @ApiModelProperty("取数")
    private JSONObject obtainData;
}
