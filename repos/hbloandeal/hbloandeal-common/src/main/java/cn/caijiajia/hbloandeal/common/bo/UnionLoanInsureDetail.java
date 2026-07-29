package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2020-03-08
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnionLoanInsureDetail {
    private String title;
    private List<InsureItem> itemList;
    private String insureDesc;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InsureItem {
        @ApiModelProperty("key")
        private String key;
        @ApiModelProperty("描述值")
        private String desc;
    }
}
