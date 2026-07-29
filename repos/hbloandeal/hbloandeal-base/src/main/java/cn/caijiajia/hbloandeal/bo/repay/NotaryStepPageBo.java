package cn.caijiajia.hbloandeal.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * 协商还款-赋强公正状态和步骤状态页面配置
 *
 * @author chenyeting
 * @date 2023/11/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotaryStepPageBo {

    private Map<String, NotaryPageBo> notaryPageBo;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotaryPageBo {
        @ApiModelProperty("图片url")
        private String imageUrl;

        @ApiModelProperty("描述文案")
        private String desc;

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("提示")
        private String prompt;
    }
}