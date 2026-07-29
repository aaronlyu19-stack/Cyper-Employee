package cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 还享花人工扣款查询-请求参数
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:01 下午
 */
@Data
public class EnjoyQueryReq implements Serializable {

    private static final long serialVersionUID = 5990736063254161304L;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("UID")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobileNo;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("交易类型")
    private String tradeType;

}
