package cn.caijiajia.repayengine.common.req;


import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/11/9
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款申请提交请求")
public class RepayApplyReq {

    @ApiModelProperty("还款申请版本号，前端无须使用")
    private String grayVersion;

    @ApiModelProperty("还款申请灰度标识，前端无须使用")
    private String grayTag;

    @NotNull(message = "bizSerial 不能为空")
    @ApiModelProperty("还款请求流水号，调用方自定义流水，请求方需保证唯一、保证幂等")
    private String bizSerial;

    @NotNull(message = "uid 不能为空")
    @ApiModelProperty("用户 ID")
    private String uid;

    @NotNull(message = "repayAmount 不能为空")
    @ApiModelProperty("本次还款总金额「单位分」")
    private Integer repayAmount;

    @NotNull(message = "repayCategory 不能为空")
    @ApiModelProperty("还款类型")
    private RepayCategory repayCategory;

    @NotNull(message = "repayWay 不能为空")
    @ApiModelProperty("还款方式")
    private RepayWay repayWay;

    @NotNull(message = "requestSource 不能为空")
    @ApiModelProperty("还款请求来源")
    private String requestSource;

    @ApiModelProperty("请求方进行业务区分用，repayengine仅透传该字段，不进行逻辑识别")
    private String repayTag;

    @Deprecated
    @ApiModelProperty("账期号")
    private String billCycle;

    @ApiModelProperty("账期号列表")
    private List<String> billNoList;

    @ApiModelProperty("还款分期明细，账单制还款必须输入，账期制还款可选")
    private List<RepayApplyReq.StageRepayApply> stageRepayApplyList;

    @NotEmpty(message = "payToolList 不能为空")
    @ApiModelProperty("支付方式列表")
    private List<RepayApplyReq.PayTool> payToolList;

    @ApiModelProperty("扩展信息，该字段不可随意传值，必须和repayengine进行业务约定")
    private Map<String, String> extInfoMap;


    @ApiModelProperty("线下还款信息，AO_OFFLINE_PAY支付方式是有效")
    private List<OffLineRepayInfo> offLineRepayList;

    public Map<String, String> fetchExtInfoMap() {
        if (extInfoMap == null) {
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("账单制还款分期明细")
    public static class StageRepayApply {

        @NotNull(message = "stageOrderNo 不能为空")
        @ApiModelProperty("订单号")
        private String stageOrderNo;

        @NotNull(message = "stagePlanNo 不能为空")
        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @ApiModelProperty("分期数")
        private Integer stageNo;

        @NotNull(message = "amount 不能为空")
        @ApiModelProperty("还款金额「单位分」")
        private Integer amount;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("支付方式明细")
    public static class PayTool {

        /**
         * WECHAT_PAY("微信支付"),
         * CARD_PAY("银行卡支付"),
         * OVER_PAY("溢缴款账户支付"),
         * COUPON_PAY("优惠券支付")
         */
        @NotNull(message = "payType 不能为空")
        @ApiModelProperty("支付方式类型")
        private PayType payType;

        /**
         * 根据PayType的不同，该字段有不同的含义
         * 卡支付：银行卡 ID,cardId<br />
         * 微信支付：payment支付流水号(微信支付先扣款后入账)<br />
         * 溢缴款支付：溢缴款账户accountId<br />
         * 优惠券抵扣：优惠券编号couponId<br />
         * 折扣券抵扣：优惠券编号couponId<br />
         * </blockquote>
         */
        @NotNull(message = "payInstrumentNo 不能为空")
        @ApiModelProperty("支付方式编号，相同PayType的payInstrumentNo不可重复")
        private String payInstrumentNo;

        /**
         * 支付工具支付金额
         */
        @NotNull(message = "payAmount 不能为空")
        @ApiModelProperty("支付金额")
        private Integer payAmount;

        @ApiModelProperty("新流程微信支付透传参数")
        private PayTool.WeChatPayParams weChatParams;

        private Map<String, String> extInfoMap;
        public Map<String, String> fetchExtInfoMap() {
            if (extInfoMap == null) {
                extInfoMap = Maps.newHashMap();
            }
            return extInfoMap;
        }

        @Getter
        @Setter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @Deprecated
        public static class WeChatPayParams {
            @ApiModelProperty("subject")
            private String subject;
            @ApiModelProperty("body")
            private String body;
            @ApiModelProperty("clientIp")
            private String clientIp;
            @ApiModelProperty("交易类型，目前使用在微信小程序拉起微信支付sdk，此字段上送请慎重")
            private String tradeType;
            @ApiModelProperty("用户标识, trade_type=JSAPI，此参数必传，用户在商户appid下的唯一标识")
            private String openid;
            @ApiModelProperty("业务编码")
            private String bizCode;
            @ApiModelProperty("是否是打包还款")
            private boolean packed;

        }
    }

}
