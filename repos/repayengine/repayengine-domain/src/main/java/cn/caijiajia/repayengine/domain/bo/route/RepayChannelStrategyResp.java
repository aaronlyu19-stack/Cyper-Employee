package cn.caijiajia.repayengine.domain.bo.route;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/12/11
 */
@Data
public class RepayChannelStrategyResp {

    /**
     * 余额成分信息决策结果
     */
    @Valid
    @NotNull
    private Map<ComponentInfoEnum, RepayComponentInfo> repayComponentInfoMap;

    /**
     * 是否需要三方分账
     */
    @NotNull
    private Boolean threeSplitAccount;

    /**
     * 扣款失败后是否payment兜底扣款
     */
    @NotNull
    private Boolean paymentDeductForFailed;

    /**
     * 是否需要资方校验扣款
     */
    private Boolean needFundCheckDeduct;
    /**
     * payment兜底扣款时bizCode
     */
    private String ddkBizCode;

    private Boolean splitAmountForPaymentLimit;

    /**
     * 分账方式: THIRD_PARTY三方，FOUR_PARTY四方
     */
    private String splitProfitsType;

    /**
     * 余额成分信息决策结果
     */
    @Data
    public static class RepayComponentInfo {

        /**
         * 扣款渠道
         */
        @NotBlank
        private String repayChannel;

        /**
         * 扣款顺序号
         */
        private Integer deductSeqNo;

        /**
         * 扣款bizCode
         */
        private String bizCode;
    }
}
