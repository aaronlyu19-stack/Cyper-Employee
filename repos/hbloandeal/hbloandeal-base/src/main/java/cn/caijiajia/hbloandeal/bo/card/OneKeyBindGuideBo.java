package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo.card
 * @BelongsProject: hbloandeal
 * @Description：一键绑卡引导
 * @date 8/31/23 3:38 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OneKeyBindGuideBo {

    /**
     * 一键绑卡引导文案
     */
    private String oneKeyBindGuideText;

    /**
     * 添加卡自动跳转
     */
    private Boolean addCardAutoJump = false;

}
