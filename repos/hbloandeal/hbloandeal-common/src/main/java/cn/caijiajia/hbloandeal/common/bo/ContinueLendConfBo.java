package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/12/4 5:40 PM
 * @description: 连续借款配置信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContinueLendConfBo {

    /**
     * 连续借款开关 1开启/0关闭
     */
    private Integer continueLendSwitch = 0;


    /**
     * 试算页半屏弹窗标题
     */
    private String halfScreenTitle;

    /**
     * 试算页半屏弹窗子标题
     */
    private String halfScreenSubTitle;

    /**
     * 连续借款半屏弹窗标题
     */
    private String continueLendHalfScreenTitle;

    /**
     * 连续借款半屏弹窗子标题
     */
    private String continueLendHalfScreenSubTitle;

    /**
     * 金额推荐描述
     */
    private String recommendDesc;

    /**
     * 半屏弹窗页面提交按钮名称
     */
    private String halfScreenPageSubmitButtonName;

    /**
     * 连续借款半屏弹窗页面提交按钮名称
     */
    private String continueSubmitButtonName;

    /**
     * continueLend相关结果缓存超时时间单位秒
     */
    private Integer continueLendCacheTime = 1800;
}
