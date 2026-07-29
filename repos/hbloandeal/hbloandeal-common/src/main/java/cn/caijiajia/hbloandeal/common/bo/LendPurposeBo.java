package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.bo
 * @date:2020/8/26
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款用途信息")
public class LendPurposeBo {
    @ApiModelProperty("借款用途列资方key")
    private Map<String, String> lendPurposeMap;

    @ApiModelProperty("借款用途富文本")
    private String defaultLendPurposeContent;
}
