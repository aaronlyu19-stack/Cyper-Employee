package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.card.common.constant.CardType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Created by Terry on 2019/9/30.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("用户返回卡信息")
public class CardInfoResp {

    @ApiModelProperty("信用卡列表")
    private List<CardInfo> lendCardList;

    /**
     * 还款卡切换-放款成功后默认为放款资方的默认卡 tryLend保持一致
     */
    @ApiModelProperty("储蓄卡列表")
    private List<CardInfo> repayCardList;

    @ApiModelProperty("默认借款卡信息")
    private DefaultCardInfo lendCardInfo;

    @ApiModelProperty("默认还款卡信息")
    private DefaultCardInfo repayCardInfo;

    // 只对借款 2.0 生效
    private boolean useLendCardAsRepayCard;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("用户卡信息")
    public static class CardInfo {

        @ApiModelProperty("卡号")
        private String cardNo;

        @ApiModelProperty("是否可用")
        private Boolean available;

        @ApiModelProperty("银行名称")
        private String bankName;

        @ApiModelProperty("卡Id")
        private String cardId;

        @ApiModelProperty("储蓄卡银行logo")
        private String bankLogo;

        @ApiModelProperty("是否是默认卡")
        private Boolean selected;

        @ApiModelProperty("不可用提示话术")
        private String msg;

        @ApiModelProperty("卡号后四位")
        private String shortCardNo;

        @ApiModelProperty("是否可以选不支持卡")
        private Boolean canSelectNonsupportCard;

        @ApiModelProperty("不支持代偿卡提示")
        private String cardNonsupportTips;

        @ApiModelProperty("卡可用与否提示信息，与上面的msg可能同时存在的")
        private String cardAvailableTips;

        @ApiModelProperty("卡类型")
        private CardType cardType;

        @ApiModelProperty("是否展示重新认证")
        private Boolean retryAuthAble = false;

        @ApiModelProperty("是否命中不支持列表")
        @JsonIgnore
        private boolean unSupportCardFlag = false;

        @ApiModelProperty("卡创建绑定时间")
        private Date createdAt;

        @ApiModelProperty("卡修改时间")
        private Date updatedAt;

        @ApiModelProperty("是否还呗默认卡")
        private Boolean hbDefaultCard;

        @ApiModelProperty("是否资方默认卡")
        private Boolean assetDefault;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("默认还款卡")
    public static class DefaultCardInfo {

        @ApiModelProperty("添加卡提示话术")
        private String addCardMsg;

        @ApiModelProperty("卡Id")
        private String cardId;

        @ApiModelProperty("操作类型")
        private String operateType;

        @ApiModelProperty("默认银行卡是否可用")
        private Boolean available;

        @ApiModelProperty("默认银行卡Logo")
        private String bankLogo;

        @ApiModelProperty("默认银行卡卡名称")
        private String bankName;

        @ApiModelProperty("设置卡提示话术")
        private String setCardMsg;

        @ApiModelProperty("卡号后四位")
        private String shortCardNo;

        @ApiModelProperty("同卡进出时提示话术")
        private String msg;

        @ApiModelProperty("对话框提示话术")
        private String dialogMsg;

        @ApiModelProperty("该资方是否需要二次绑卡")
        private Boolean doubleBindCard;

        @ApiModelProperty("是否走外部资方页面绑卡")
        private Boolean outsideAssetBind;

        @ApiModelProperty("引导跳转第三方前文案描述")
        private String jumpThirdDesc;

        @ApiModelProperty("无卡点击提交时弹出的toast")
        private String lackCardSubmitToast;

        @ApiModelProperty("仅有可用卡时，收款卡栏位是否置灰展示重新认证卡")
        private Boolean showRetryAuthCard = false;

        @ApiModelProperty("当showRetryAuthCard=true时，展示在收款卡栏位卡不可用原因，固定的")
        private String retryAuthCardShowMsg;

        @ApiModelProperty("当showRetryAuthCard=true时，展示在收款卡栏位的需要重新认证卡的卡id")
        private String showRetryAuthCardId;
    }
}
