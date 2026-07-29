package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 凭证记录响应
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@ApiModel("凭证记录响应")
@Accessors(chain = true)
public class CertificateQueryResp extends BaseResp {

    /**
     * 凭证记录
     */
    private List<Certificate> certificates;

    /**
     * 凭证
     */
    @Getter
    @Setter
    public static class Certificate{
        /**
         * 用户UID
         */
        @ApiModelProperty("用户UID")
        @JsonProperty
        private String uid;

        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        @JsonProperty
        private String billNo;

        /**
         * 资方
         */
        @ApiModelProperty("资方")
        @JsonProperty
        private String bank;

        /**
         * 凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证
         */
        @ApiModelProperty("凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证")
        @JsonProperty
        private String certificateType;

        /**
         * 文件路径
         */
        @ApiModelProperty("文件路径")
        @JsonProperty
        private String filePath;
    }
}
