package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import lombok.*;

/**
 * @Author: gyk
 * @Description: 轻资产H5-居住地配置
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightH5LendLocationConfig {

    /** 标题栏 */
    private String title;

    /** 提示 */
    private String tips;

    /** 输入框标题 */
    private String inputKey;

    /**输入框内容*/
    private String inputValue;

    /**
     * 拒绝按钮信息
     */
    private ConfirmInfo.NegativeInfo negativeInfo;

    /**
     * 成功按钮信息
     */
    private ConfirmInfo.PositiveInfo positiveInfo;

    /** 底部提示 */
    private String bottomTips;

}
