package cn.caijiajia.payment.domain.bo.manage.mgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Data
@ApiModel(description = "渠道商户号配置")
public class PayChannelMerchantIdInfoBo {

    /**
     * 支付渠道
     */
    @ApiModelProperty("支付渠道")
    private String payChannel;

    /**
     * 渠道名称
     */
    @ApiModelProperty("渠道名称")
    private String payChannelName;

    /**
     * 商户号
     */
    @ApiModelProperty("商户信息")
    private List<MerchantIdShotInfo> merchantIdShotInfos;

    @Data
    @ApiModel(description = "商户信息")
    public static class MerchantIdShotInfo {
        /**
         * 主键
         */
        @ApiModelProperty("主键")
        private Long id;

        /**
         * 商户号
         */
        @ApiModelProperty("商户号")
        private String merchantId;

        private Date updatedAt;
    }
}
