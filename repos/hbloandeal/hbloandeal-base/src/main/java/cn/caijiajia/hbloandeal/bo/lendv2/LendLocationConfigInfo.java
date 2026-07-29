package cn.caijiajia.hbloandeal.bo.lendv2;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 居住地配置服务类
 *
 * @author sjh
 * @date 2022/4/24 10:03 AM
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendLocationConfigInfo {
    @ApiModelProperty("借款居住地地址数量")
    private Integer lendLocationNum;

    @ApiModelProperty("缓存时间")
    private Integer cacheTime;
}
