package cn.caijiajia.payment.domain.bo.manage.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by zengxiaojie on 2019/6/21.
 */
@Data
@ApiModel(description = "商户号详情查询")
public class QueryMerchantIdDetailReq {

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String payChannel;

    /**
     * 商户号
     */
    @ApiModelProperty("商户号")
    private String merchantId;

}
