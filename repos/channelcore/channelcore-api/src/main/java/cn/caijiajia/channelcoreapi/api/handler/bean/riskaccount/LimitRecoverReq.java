package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 额度恢复请求对象
 *
 * @author wangtaotao
 * @date 2025/10/01 15:12
 */
@Getter
@Setter
@Accessors(chain = true)
public class LimitRecoverReq extends BaseReq {

    private static final long serialVersionUID = -2750759341258060229L;
    /**
     * 业务流水号
     */
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerial;
    /**
     * 交易类型
     */
    @NotBlank(message = "交易类型不能为空")
    private String transType;

    /**
     * 恢复额度明细列表
     */
    @Valid
    @NotNull(message = "恢复额度明细列表不能为空")
    private List<LimitRecoverDetail> limitRecoverDetailList;

    /**
     * 恢复额度明细
     */
    @Getter
    @Setter
    public static class LimitRecoverDetail {
        /**
         * 交易金额
         */
        @NotNull(message = "交易金额不能为空")
        private Integer amount;
        /**
         * 交易流水号
         */
        @NotBlank(message = "交易流水号不能为空")
        private String transSerial;

        /**
         * 渠道借款流水号
         */
        private String channelLendSerial;
        /**
         * 渠道还款流水号
         */
        private String channelRepaySerial;
    }

}
