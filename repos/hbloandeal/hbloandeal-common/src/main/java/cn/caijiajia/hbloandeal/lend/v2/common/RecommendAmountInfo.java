package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019 /11/19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendAmountInfo {

    @ApiModelProperty("推荐金额key")
    private String recommendAmountKey;

    @ApiModelProperty("推荐金额列表")
    private List<RecommendAmount> recommendAmountList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendAmount{
        @ApiModelProperty("推荐金额")
        private Integer amount;

        @ApiModelProperty("推荐金额图标")
        private String iconText;
    }

}
