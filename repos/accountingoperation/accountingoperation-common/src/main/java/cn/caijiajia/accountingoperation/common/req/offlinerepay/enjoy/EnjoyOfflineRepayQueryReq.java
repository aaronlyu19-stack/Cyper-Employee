package cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 还享花-账单-查询Req
 * @author: xiajiyun
 * @createDate: 2021-12-24 4:53 下午
 */
@Data
public class EnjoyOfflineRepayQueryReq implements Serializable {

    private static final long serialVersionUID = 3810007848391276416L;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("手机号")
    private String phoneNum;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("交易类型")
    private String tradeType;
}
