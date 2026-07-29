package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;

/**
 * 人行协议展示配置内容
 *
 * @author shehong
 * @date 2019/4/18
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PbcAgreementPopBo {

    //协议复选框设置
    //默认是否勾选
    private Boolean defaultCheck;

    /**
     * 同意协议的话术(包括借款协议）
     */
    private List<AgreementBo> agreementList;

    /**
     * 同意协议的话术
     */
    private String checkDesc;

    /**
     * 同意协议的话术（协议弹框里的话术）
     */
    private String checkPopDesc;

    /**
     * 未勾选时的弹窗提示话术
     */
    private String tipForUnchecked;

    /**
     * 协议弹窗设置
     * 当前资方是否支持人行协议弹窗
     */
    private Boolean showAgreement;

    private Boolean needCheckBox;

    /**
     * 人行协议弹框标题
     */
    private String title;

    /**
     * 人行协议弹框内容
     */
    private String protocolUrl;

    /**
     * 人行弹框按钮名称
     */
    private String popButtonName;

    /**
     * 是否倒计时弹框
     */
    private Boolean needCountDown;

    /**
     * 倒计时时间，秒
     */
    private Integer countDownTimes;

    /**
     * 是否需要人行协议弹窗，在代码中组装赋值
     */
    private Boolean needPeopleCredit = false;

    /**
     * 是否需要滑动到底部
     */
    private Boolean needSlideDown = false;

    // ========== REQ-35108 分区确认弹窗（separate）by 资方配置 ==========

    /**
     * 弹窗样式：combine 融合弹窗（默认）/ separate 分区确认弹窗。
     * 未配置视为 combine，保证一期存量不受影响。
     */
    private String popStyle;

    /**
     * 费用分区进度条名称 → costDetailTab.progressName（默认「成本明示表」）
     */
    private String costProgressName;

    /**
     * 协议分区进度条名称 → loanAgreementTab.progressName（默认「借款相关协议」）
     */
    private String agreementProgressName;

    /**
     * 费用分区按钮文案 → costDetailTab.buttonName（默认「确认并下一步」）
     */
    private String costButtonName;

    /**
     * 费用分区倒计时秒数 → costDetailTab.countDownTimes。
     * 与协议倒计时（取一期强弹配置 countDownTimes）区分，独立取值。
     */
    private Integer costCountDownTimes;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgreementBo {

        //协议名称
        private String agreementName;

        //协议路径
        private String agreementUrl;

        //是否是公共借款协议
        private Boolean isOldLendProtocol;
    }
}
