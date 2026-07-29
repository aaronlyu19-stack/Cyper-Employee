package cn.caijiajia.repayfront.audit.dto.repay;

import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.constants.UserAccType;
import com.google.common.collect.Maps;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Data
public class RepayPolicyUserInfo {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 关联本次业务，对于子业务不唯一
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 全链路追踪ID，用于关联预审、审核、还款全流程（可选）
     */
    private String repayFlowId;

    @NotNull(message = "magicKeyByUid 不能为空")
    private Map<String, Boolean> magicKeyByUid = Maps.newHashMap();

    /**
     * 客气-特征平台配置标签值
     * key：配置的featureKey
     * value：标签平台的返回值
     */
    private Map<String, String> featureValueByKeyMap = Maps.newHashMap();

    @Valid
    @NotNull(message = "repayElementInfo 不能为空")
    private RepayElementInfo repayElementInfo;

    @Data
    public static class RepayElementInfo {

        @Valid
        @NotNull(message = "repayAuditElementInfo「还款审核组成信息」不能为空")
        private RepayAuditElementInfo repayAuditElementInfo;

        @NotNull(message = "stageCount「分期数」不能为空")
        private Integer stageCount;

        @NotBlank(message = "coupon「优惠券」不能为空")
        private String coupon;

        @NotNull(message = "orderAmount「订单原始应还款金额」不能为空")
        private Integer orderAmount;

        @NotBlank(message = "assetBank「资方」不能为空")
        private String assetBank;

        @NotBlank(message = "businessType「业务类型」不能为空")
        private String businessType;

        @NotBlank(message = "assetId「资方产品Id」不能为空")
        private String assetId;

        @NotNull(message = "accType「用户账户类型」不能为空")
        private UserAccType accType;

        /**
         * 提前结清 提前日期
         */
        @NotNull(message = "earlySettleDateInterval「提前结清提前日期」不能为空")
        private Integer earlySettleDateInterval;

        /**
         * 借款日期
         * 注：还享花无需关注该字段
         */
        @NotNull(message = "lendDate「借款日期」不能为空")
        private LocalDate lendDate;

        @NotNull(message = "leftPrincipal「订单在贷本金」不能为空")
        private Integer leftPrincipal;

        /**
         * 注意，此字段不完全等同于loan中记录的fee字段，请注意
         */
        @NotNull(message = "leftFee「订单未还利息」不能为空")
        private Integer leftFee;


        /**
         * 订单所属渠道
         */
        private String channel;
    }

}
