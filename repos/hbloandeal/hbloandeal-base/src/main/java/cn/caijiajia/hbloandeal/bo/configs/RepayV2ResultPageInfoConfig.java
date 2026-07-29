package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.repay.bo.RepayResultWaitingTimeInfo;
import lombok.*;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.bo.configs
 * @date:2020/11/25
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayV2ResultPageInfoConfig {

    /** 状态按钮配置 */
    private Map<String, ButtonGroup> buttonGroupMap;

    /** 主页按钮信息 */
    private RepayResultLendButton homeButton;

    /** 主页按钮信息 */
    private RepayResultRepayButton repayButton;

    /** 借款按钮信息 */
    private Map<String, RepayResultLendButton> lendButton;

    /** 其他按钮信息 */
    private RepayResultLendButton otherButton;

    /** 结果页等待信息*/
    private RepayResultWaitingTimeInfo repayResultWaitingTimeInfo;

    /** 结果页额度信息，在借一笔*/
    private String recoverLimitMsg;
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ButtonGroup{

        private RepayButtonInfo negativeButtonInfo;

        private RepayButtonInfo positiveButtonInfo;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayButtonInfo{

        private String buttonType;

        private Boolean light;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayResultLendButton {

        private String text;

        private String tip;

        private String description;

        private String url;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayResultRepayButton {
        private String text;

        private String tip;

        private String todayDescription;

        private String description;

        private String exceedDescription;

        private String url;
    }
}
