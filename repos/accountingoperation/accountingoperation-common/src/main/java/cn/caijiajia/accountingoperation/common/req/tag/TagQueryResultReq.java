package cn.caijiajia.accountingoperation.common.req.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 查询打标结果请求体
 * @Date:Create: in 2024/5/16 15:50
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询打标结果请求体")
public class TagQueryResultReq {

    @ApiModelProperty("订单号列表")
    private List<String> orderNos;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("打标批次号")
    private String requestSerial;

    @ApiModelProperty("打标渠道")
    private TagSourceEnum tagSourceEnum;
}
