package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/12/25 3:50 PM
 * @description: 卡详情页配置
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardDetailsConfBo {

    /**
     * 是否检查解绑卡
     */
    private boolean checkUnbindCard;

    /**
     * 校验解绑卡超时时间
     */
    private Integer checkUnbindTimeOut = 500;

    /**
     * 页面顶部跑马灯提示信息
     */
    private String pageTopTip;
}
