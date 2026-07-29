package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@ApiModel(value = "信托余额查询请求报文")
public class QueryTrustAccountRequest {

    @ApiModelProperty(value = "资方名称")
    @JSONField(name = "bank")
    private String bank;//产品编号


}
