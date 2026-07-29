package cn.caijiajia.loancore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 文件入账通知请求对象
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ApiModel("文件入账通知请求")
@Accessors(chain = true)
public class FileIncomeNoticeReq {

    /**
     * 批次号
     */
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不能为空")
    private String batchNo;

    /**
     * OSS桶名
     */
    @ApiModelProperty("OSS桶名")
    @NotBlank(message = "OSS桶名不能为空")
    private String bucketName;

    /**
     * 来源
     */
    @ApiModelProperty("来源")
    @NotBlank(message = "来源不能为空")
    private String source;

    /**
     * 文件入账对象
     */
    @ApiModelProperty("文件入账对象")
    @NotNull(message = "文件入账对象不能为空")
    @Valid
    private List<FileIncomeItem> fileIncomeItems;

    /**
     * 文件入账对象
     */
    @Getter
    @Setter
    @Accessors(chain = true)
    public static class FileIncomeItem {
        /**
         * @see cn.caijiajia.loancore.common.type.RechargeFileTypeEnum
         */
        @ApiModelProperty("文件类型")
        @NotBlank(message = "文件类型不能为空")
        private String fileType;

        @ApiModelProperty("总条数")
        @NotNull(message = "总条数不能为空")
        private Long totalCount;
    }
}
