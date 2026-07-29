package cn.caijiajia.hbloandeal.lend.resp;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/1
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PbcAgreementResp {

    @ApiModelProperty("协议重构开关")
    private boolean agreementOptimizeSwitch = false;


    @ApiModelProperty("是否滑动到底部")
    private Boolean finalNeedSlideDown;

    @ApiModelProperty("是否倒计时")
    /**若拼接多份强弹协议，有的倒计时配置5s有的配置3s，则使用5s；*/
    private Boolean finalNeedCountDown;

    @ApiModelProperty("倒计时时间,秒")
    private Integer finalCountDownTimes;

    /**
     * 若拼接多份强弹协议，有的配置倒计时3s，有的配置滑动倒计时，则都需使用，文案：先展示倒计时，再展示滑动到底部文案
     */
    @ApiModelProperty("滑动到底部的文案")
    private String slideDownButtonTip;

    @ApiModelProperty("协议弹框按钮名称")
    private String finalPopButtonName;

    @ApiModelProperty("阅读并确认下列协议")
    private String finalTitle;

    @ApiModelProperty("滑动提示Toast")
    private String slideDownTipToast;

    @ApiModelProperty("倒计时按钮文案")
    private String countDownButtonTip;

    @ApiModelProperty("协议弹出样式")
    private String agreementStyle;

    private List<PbcAgreement> popContractBeanList;

    // ========== REQ-34839 息费明细改造新增字段 ==========

    /**
     * @deprecated REQ-35108 起以 {@link #agreementRenderType} 三态枚举扩展替换；
     * 已上线，后端继续赋值（COMBINE/SEPARATE=true、LEGACY=false）兼容老前端，新前端改读 agreementRenderType。
     */
    @Deprecated
    @ApiModelProperty("息费改造开关，true=前端走息费明细弹窗新逻辑（已废弃，见 agreementRenderType）")
    private Boolean costDetailSwitch;

    @ApiModelProperty("按资方分组的协议列表（息费明细融合弹窗 COMBINE 使用）")
    private List<LenderAgreementV2> popContractBeanV2List;

    // ========== REQ-35108 分区确认弹窗新增字段 ==========

    @ApiModelProperty("协议弹窗渲染类型：LEGACY 原生强弹 / COMBINE 融合弹窗 / SEPARATE 分区确认，前端据此选渲染路径")
    private String agreementRenderType;

    @ApiModelProperty("分区确认弹窗分区数据（SEPARATE 使用，含费用分区 + 协议分区）")
    private PopContractBeanV3 popContractBeanV3;

    /**
     * 按资方分组的协议列表（REQ-34839 息费明细弹窗）
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LenderAgreementV2 {

        @ApiModelProperty("资方中文名称，前端展示 tab 名")
        private String bankName;

        @ApiModelProperty("资方编码（如 CIBIT）")
        private String bankCode;

        @ApiModelProperty("该资方的协议列表")
        private List<PbcAgreementV2> agreementList;
    }

    /**
     * 息费明细弹窗协议项（REQ-34839），包含现有 PbcAgreement 全部字段并新增 isCostDetail
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PbcAgreementV2 {

        @ApiModelProperty("协议路径")
        private String protocolUrl;

        @ApiModelProperty("协议名称")
        private String agreementName;

        @ApiModelProperty("是否固定借款协议（true=配置固定外露的借款协议，区别于协议系统返回的强弹/人行协议）")
        private Boolean fixedLendAgreement;

        /**
         * 协议类型（源自协议平台 Contract.contractType）。
         * <p>
         * REQ-35108 内部分区标记：SEPARATE 组装时据此把息费明示表归入费用分区、其余归入协议分区；
         * 仅后端内部使用，不下发前端（COMBINE/SEPARATE 均忽略）。
         */
        @JsonIgnore
        @JSONField(serialize = false)
        private String contractType;

    }

    /**
     * 分区确认弹窗分区数据（REQ-35108）：费用分区 + 协议分区，结构对称。
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PopContractBeanV3 {

        @ApiModelProperty("费用相关信息分区（第一步，含息费明示表）")
        private AgreementTabV3 costDetailTab;

        @ApiModelProperty("借款协议分区（第二步）")
        private AgreementTabV3 loanAgreementTab;
    }

    /**
     * 分区确认弹窗单个分区（REQ-35108）：进度条名/按钮/倒计时/滑动 + 各资方协议。
     * <p>
     * 两个分区（费用/协议）共用本结构，各自独立控制倒计时（费用取新配置 costCountDownTimes，协议取一期强弹配置）。
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgreementTabV3 {

        @ApiModelProperty("内容进度条名称（如 成本明示表 / 借款相关协议）")
        private String progressName;

        @ApiModelProperty("分区按钮文案")
        private String buttonName;

        @ApiModelProperty("是否倒计时")
        private Boolean needCountDown;

        @ApiModelProperty("倒计时秒数")
        private Integer countDownTimes;

        @ApiModelProperty("是否需要滑动到底部")
        private Boolean needSlideDown;

        @ApiModelProperty("该分区各资方协议列表")
        private List<LenderAgreementV3> lenderList;
    }

    /**
     * 分区确认弹窗按资方分组的协议（REQ-35108）。
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LenderAgreementV3 {

        @ApiModelProperty("资方中文名称，前端展示 tab 名")
        private String bankName;

        @ApiModelProperty("资方编码（如 CIBIT）")
        private String bankCode;

        @ApiModelProperty("该资方在本分区的协议列表")
        private List<PbcAgreementV3> agreementList;
    }

    /**
     * 分区确认弹窗协议项（REQ-35108），仅含协议本身（分区归属由所在 tab 表达）。
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PbcAgreementV3 {

        @ApiModelProperty("协议名称")
        private String agreementName;

        @ApiModelProperty("协议路径")
        private String protocolUrl;

        @ApiModelProperty("是否固定借款协议")
        private Boolean fixedLendAgreement;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PbcAgreement {

        @ApiModelProperty("协议弹框标题")
        private String title;

        @ApiModelProperty("协议路径")
        private String protocolUrl;

        @ApiModelProperty("协议名称")
        private String agreementName;

        @ApiModelProperty("协议弹框按钮名称")
        private String popButtonName;

        @ApiModelProperty("是否倒计时")
        private Boolean needCountDown;

        @ApiModelProperty("倒计时时间,秒")
        private Integer countDownTimes;

        @ApiModelProperty("滑动到底部的文案")
        private String slideDownDesc;

        @ApiModelProperty("是否滑动到底部")
        private Boolean needSlideDown;
    }
}
