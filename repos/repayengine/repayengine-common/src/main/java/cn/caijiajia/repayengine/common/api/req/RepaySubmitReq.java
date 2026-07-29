package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.PayType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款提交请求
 * @description: 还款提交请求
 * @author: wuqingwu
 * @create: 2024/09/05 15:03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交请求")
public class RepaySubmitReq {

    /**
     * 请求流水号，唯一
     */
    @ApiModelProperty("请求流水号")
    @NotBlank(message = "请求流水号不能为空")
    private String bizSerial;
    /**
     * 用户标识
     */
    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    @NotNull(message = "还款金额不能为空")
    private Integer repayAmount;
    /**
     * 还款分期明细
     */
    @ApiModelProperty("还款分期明细")
    @NotNull(message = "还款分期明细不能为空")
    private List<StagePlanItem> stagePlanItemList;
    /**
     * 支付方式信息
     */
    @ApiModelProperty("支付方式")
    @NotNull(message = "支付方式不能为空")
    private List<PayItem> payItemList;
    /**
     * 扣款信息
     * 【小贷无担保迁移改造】调整为可选字段
     * 无担保场景下通过deductBills字段传递扣款信息，此字段可为空
     */
    @ApiModelProperty("扣款信息")
//    @NotNull(message = "扣款信息不能为空")
    private DeductInfo deductInfo;
    /**
     * 扩展信息
     */
    @ApiModelProperty("扩展信息")
    private Map<String,String> extInfoMap;
    /**
     * 还款时间
     */
    @ApiModelProperty("还款时间,不传按照当前时间")
    private Date repayDate;

    /**
     * 请求来源
     */
    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;


    /**
     * 扣款单信息，无担保数禾扣完通知记录
     * 传该信息时只进行数据落库和扣款记账
     */
    @ApiModelProperty("扣款单信息")
    private List<DeductBillReq> deductBills;

    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanItem {
        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        @NotBlank(message = "订单号不能为空")
        private String stageOrderNo;
        /**
         * 分期号
         */
        @ApiModelProperty("分期号")
        @NotBlank(message = "分期号不能为空")
        private String stagePlanNo;
        /**
         * 期数
         */
        @ApiModelProperty("期数")
        @NotNull(message = "期数不能为空")
        private Integer stageNo;
        /**
         * 金额
         */
        @ApiModelProperty("金额")
        @NotNull(message = "金额不能为空")
        private Integer amount;
    }



    /**
     * 支付方式明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayItem {

        /**
         * DEBIT_CARD("银行卡支付"),
         * AO_OFFLINE_PAY("线下支付"),
         */
        @NotNull(message = "payType 不能为空")
        @ApiModelProperty("支付方式类型")
        private PayType payType;

        /**
         * 根据PayType的不同，该字段有不同的含义，如：<br />
         * <blockquote>
         * 卡支付：银行卡卡号<br />
         * 线下支付：线下支付流水号
         * </blockquote>
         */
        @NotNull(message = "支付工具号不能为空")
        @ApiModelProperty("支付工具号号，根据PayType的不同，该字段有不同的含义，与相同 PayType 不可重复")
        private String payInstrumentNo;

        /**
         * 金额「单位分」
         */
        @NotNull(message = "payAmount 不能为空")
        @ApiModelProperty("支付总金额")
        private Integer payAmount;


    }


    /**
     * 扣款明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductInfo {
        @ApiModelProperty("扣款流水号不能为空")
        private String deductBizSerialNo;

        @ApiModelProperty("扣款商户号")
        private String deductMerchantNo;

        @ApiModelProperty("扣款方式")
        @NotBlank(message = "扣款方式不能为空")
        private DeductWay deductWayEnum;

        @ApiModelProperty("扣款金额")
        private Integer deductAmount;

        @ApiModelProperty("扣款时间")
        private Date deductSuccessTime;

        @ApiModelProperty("分账金额")
        private Integer deductShareAmount;

        @ApiModelProperty("分账方")
        private String deductShareSubject;

        @ApiModelProperty("支付渠道,三方支付时不能为空")
        private String deductChannel;


        //扣款迁移后新增
        @ApiModelProperty("扣款,小贷扣款时不能为空")
        private String bizCode;

        @ApiModelProperty("扣款,小贷扣款时不能为空")
        private List<PayContractInfo> payContractInfos;


    }

    /**
     * 支付协议信息
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayContractInfo {

        @ApiModelProperty("协议号")
        private String contractNo;
        @ApiModelProperty("渠道")
        private String payChannel;

    }
}
