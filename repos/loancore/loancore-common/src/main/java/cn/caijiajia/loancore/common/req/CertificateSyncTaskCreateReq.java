package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.type.CertificateTypeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量凭证同步任务创建请求
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@ApiModel("批量凭证同步任务创建请求")
@Accessors(chain = true)
public class CertificateSyncTaskCreateReq {

    /**
     * 凭证同步任务列表
     */
    @ApiModelProperty(value = "凭证同步任务列表", required = true)
    @NotEmpty(message = "凭证同步任务列表不能为空")
    @Valid
    @JsonProperty
    private List<CertificateSyncTaskItem> tasks;

    /**
     * 凭证同步任务
     */
    @Getter
    @Setter
    @ApiModel("凭证同步任务")
    @Accessors(chain = true)
    public static class CertificateSyncTaskItem {

        /**
         * 用户UID
         */
        @ApiModelProperty(value = "用户UID", required = true)
        @NotBlank(message = "用户UID不能为空")
        @JsonProperty
        private String uid;

        /**
         * 订单号
         */
        @ApiModelProperty(value = "订单号", required = true)
        @NotBlank(message = "订单号不能为空")
        @JsonProperty
        private String billNo;

        /**
         * 资方
         */
        @ApiModelProperty(value = "资方", required = true)
        @NotBlank(message = "资方不能为空")
        @JsonProperty
        private String bank;

        /**
         * 凭证类型
         * @see cn.caijiajia.loancore.common.type.CertificateTypeEnum
         */
        @ApiModelProperty(value = "凭证类型", required = true)
        @NotBlank(message = "凭证类型不能为空")
        @JsonProperty
        private String certificateType;

        /**
         * 文件路径
         */
        @ApiModelProperty(value = "文件路径", required = true)
        @NotBlank(message = "文件路径不能为空")
        @JsonProperty
        private String filePath;
    }
}
