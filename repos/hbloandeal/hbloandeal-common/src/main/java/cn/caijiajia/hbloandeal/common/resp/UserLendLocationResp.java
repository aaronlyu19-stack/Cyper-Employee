package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhuoLing2298
 * @description UserLendLocationResp
 * @date 2021/9/18 5:31 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款所在地返回参数")
public class UserLendLocationResp {

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("所在地列表")
    private List<String> locationList;

    @ApiModelProperty("借款类型")
    private String lendType;



}
