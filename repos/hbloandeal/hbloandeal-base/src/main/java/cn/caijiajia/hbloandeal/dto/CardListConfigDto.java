package cn.caijiajia.hbloandeal.dto;

import cn.caijiajia.hbloandeal.bo.card.OneKeyBindGuideBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/11/25 5:02 PM
 * @description: 卡列表配置信息聚合对象
 * <p>
 * 用于在方法间传递配置信息，避免多次重复查询配置。
 * 这是一个内部使用的数据传输对象（DTO）。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardListConfigDto {

    /**
     * 切换卡列表不试算灰度开关
     */
    boolean switchCardNoTrial;
    /**
     * 页面配置信息
     */
    LendV2PageBo pageConfig;
    /**
     * 一键绑卡引导信息
     */
    OneKeyBindGuideBo oneKeyBindGuide;

}
