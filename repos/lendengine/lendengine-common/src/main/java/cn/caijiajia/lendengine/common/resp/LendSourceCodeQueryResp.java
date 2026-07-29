package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.SimpleValueResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author bitkylin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "百信结果回调请求")
public class LendSourceCodeQueryResp {

    @ApiModelProperty(value = "借款来源列表")
    private List<SimpleValueResp> lendSourceCodeList;
}
