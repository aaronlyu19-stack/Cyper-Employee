package cn.caijiajia.payment.domain.bo.manage.mgr;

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
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "业务类型和商户号")
public class BizTypeAndMerchantIdBo {

    private List<BizTypes> bizTypes;

    private List<MerchantId> merchantIds;

    /**
     * 业务类型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "业务类型")
    public static class BizTypes {

        @ApiModelProperty("业务类型")
        private String bizType;

        @ApiModelProperty("业务类型名称")
        private String bizTypeName;

    }

    /**
     * 商户基本信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "商户基本信息")
    public static class MerchantId {

        @ApiModelProperty("商户号")
        private String merchantId;

        @ApiModelProperty("商户名称")
        private String merchantName;

    }
}
