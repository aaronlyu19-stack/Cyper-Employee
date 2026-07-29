package cn.caijiajia.hbloandeal.lend.v4;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款额度缓存数据
 *
 * @author: gyk
 * @date: 2023/02/20
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendLimitCacheBo {

    @ApiModelProperty("用户可用额度")
    private Integer availableLimit;

    @ApiModelProperty("用户对客可用额度")
    private Integer customerAvailableLimit;

    @ApiModelProperty("借款方案最小借款金额")
    private Integer minLend;
}
