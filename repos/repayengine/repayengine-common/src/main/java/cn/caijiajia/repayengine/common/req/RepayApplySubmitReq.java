package cn.caijiajia.repayengine.common.req;


import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
public class RepayApplySubmitReq implements ILogExtend {

    @NotNull(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "requestSource 不能为空")
    private String requestSource;

    @NotNull(message = "bizSerial 不能为空")
    @ApiModelProperty("提交流⽔号，请求方需保证唯一、保证幂等")
    private String bizSerial;

    @NotNull(message = "repayAmount 不能为空")
    @ApiModelProperty("还款金额「单位分」")
    private Integer repayAmount;

    @NotNull(message = "repayType 不能为空")
    @ApiModelProperty("还款类型")
    private RepayType repayType;

    @NotNull(message = "repayWay 不能为空")
    @ApiModelProperty("还款方式")
    private RepayWay repayWay;

    @ApiModelProperty("请求方进行业务区分用，repayengine仅透传该字段，不进行逻辑识别")
    private String repayTag;

    @ApiModelProperty("账期号")
    @Deprecated
    private String billCycle;

    @ApiModelProperty("账期号列表，支持多账期还款")
    private List<String> billNoList;

    @ApiModelProperty("场景码")
    private String sceneCode;

    @ApiModelProperty("还款分期列表")
    private List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList;

    @NotEmpty(message = "payItemList 不能为空")
    @ApiModelProperty("支付信息列表")
    private List<RepayApplySubmitReq.PayItem> payItemList;

    @ApiModelProperty("扩展信息，该字段不可随意传值，必须和repayengine进行业务约定")
    private Map<String, String> extInfoMap;

    @ApiModelProperty("线下还款信息，AO_OFFLINE_PAY支付方式是有效")
    private List<OffLineRepayInfo> offLineRepayList;

    @ApiModelProperty("流程灰度版本，不需要传该值。用于控制接口版本")
    @Deprecated
    private String grayVersion;

    @ApiModelProperty("灰度标记，不需要传该值。用于灰度控制")
    @Deprecated
    private String grayTag;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("requestSource", requestSource);
        map.put("repayType", repayType);
        map.put("repayWay", repayWay);
        map.put("sceneCode", sceneCode);
        map.put("payTypeList", CollectionUtils.isNotEmpty(payItemList) ? payItemList.stream().map(PayItem::getPayType).collect(Collectors.toList()) : null);
        return map;
    }


    public Map<String,String> fetchExtInfoMap(){
        if(extInfoMap == null){
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanItem {

        /**
         * WECHAT_PAY("微信支付"),
         * DEBIT_CARD("银行卡"),
         * OVER_PAY("溢缴款")
         * UNCHECK("非RE发起扣款")
         */
        @NotNull(message = "payType 不能为空")
        @ApiModelProperty("支付方式")
        private PayType payType;
        /**
         * 订单号
         */
        @Deprecated
        @NotNull(message = "orderNo 不能为空,该参数即将作废，使用 stageOrderNo 代替")
        @ApiModelProperty("订单号")
        private String orderNo;

        @NotNull(message = "stageOrderNo 不能为空")
        @ApiModelProperty("订单号")
        private String stageOrderNo;

        /**
         * 分期订单号
         */
        @ApiModelProperty("分期订单号")
        private String stagePlanNo;

        /**
         * 分期订单号
         */
        @ApiModelProperty("分期号")
        private Integer stageNo;

        /**
         * 金额「单位分」
         * 此金额无用，后续移除
         */
        @NotNull(message = "amount 不能为空")
        @ApiModelProperty("金额「单位分」")
        @Deprecated
        private Integer amount;

        /**
         * 扩展信息，暂时不可使用
         */
        private String extInfo;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayItem {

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
         * 根据PayType的不同，该字段有不同的含义，如：<br />
         * <blockquote>
         * 卡支付：银行卡 ID,cardId<br />
         * 微信支付：payment支付流水号(微信支付先扣款后入账)<br />
         * 微信支付新流程，为尽少改动，此参数必传，值无意义，该参数后续被覆盖，上游可传任意值。2021年01月29日14:33:39
         * 溢缴款支付：溢缴款账户accountId<br />
         * 优惠券抵扣：优惠券编号couponId
         * </blockquote>
         */
        @NotNull(message = "payInstrumentNo 不能为空")
        @ApiModelProperty("支付方式编号，根据PayType的不同，该字段有不同的含义，与相同 PayType 不可重复")
        private String payInstrumentNo;

        /**
         * 金额「单位分」
         */
        @NotNull(message = "payAmount 不能为空")
        @ApiModelProperty("支付总金额")
        private Integer payAmount;

        @ApiModelProperty("新流程微信支付透传参数")
        @Deprecated
        private PayItem.WeChatPayParams weChatParams;

        @ApiModelProperty("扩展信息，该字段不可随意传值，必须和repayengine进行业务约定")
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
