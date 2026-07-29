package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.AccountFileType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 文件上传请求
 *
 * @author: wuqingwu
 * @create: 2025/04/29 14:12
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "文件上传请求")
public class FileUploadReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    @NotNull(message = "文件类型不能为空")
    private AccountFileType fileType;

    /**
     * 文件
     */
    @ApiModelProperty("文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @NotBlank(message = "创建人不能为空")
    private String createBy;
}
