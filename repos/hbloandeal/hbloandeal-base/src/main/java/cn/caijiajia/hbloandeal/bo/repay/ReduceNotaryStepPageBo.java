package cn.caijiajia.hbloandeal.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * 协商还款-赋强公正状态和步骤状态页面配置
 *
 * @author chenyeting
 * @date 2023/01/03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReduceNotaryStepPageBo {

    private Map<String, NotaryPageBo> notaryPageBo;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotaryPageBo {
        @ApiModelProperty("图片url")
        private String imageUrl;

        @ApiModelProperty("提示文案")
        private String promptContent;

        @ApiModelProperty("标题")
        private String title;

    }
}