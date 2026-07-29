package cn.caijiajia.payment.domain.bo.manage.mgr;

import cn.caijiajia.payment.common.req.MulShareInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@ApiModel(description = "业务编码")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BizCodeConfigDetailBo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    private String bizCode;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    private String bizName;

    /**
     * 业务描述
     */
    @ApiModelProperty("业务描述")
    private String bizDesc;

    /**
     * 支付渠道
     */
    @ApiModelProperty("支付渠道")
    private List<PayChannelAndBizType> payChannelAndBizTypes;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PayChannelAndBizType {

        /**
         * 支付渠道
         */
        @ApiModelProperty("支付渠道")
        private String payChannel;

        /**
         * 渠道能力和商户号
         */
        @ApiModelProperty("渠道能力和商户号")
        private List<ChannelBizType> channelBizTypes;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChannelBizType {
        /**
         * 渠道支持的业务类型「渠道能力」
         */
        @ApiModelProperty("渠道支持的渠道能力")
        private String channelBizType;

        /**
         * 业务类型启用状态，默认启用
         */
        @ApiModelProperty("是否启用")
        private Boolean enabled;

        /**
         * 商户号
         */
        @ApiModelProperty("商户号")
        private String merchantId;

        @ApiModelProperty("多方分账信息")
        private List<MulShareInfo> mulShareInfos;

    }
}


