package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo.card
 * @BelongsProject: hbloandeal
 * @Description：借款试算卡列表优化配置bo
 * @date 8/30/23 10:40 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialschemeCardListOptimizeConfBo {

    /**
     * 试算页一键绑卡引导灰度开关
     */
    private Boolean oneKeyBindGuideGray = false;

    /**
     * 试算页一键绑卡引导文案
     */
    private String oneKeyBindGuideText;

}
