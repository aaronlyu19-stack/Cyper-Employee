package cn.caijiajia.payment.client.wrapper.filegw;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.File;

/**
 * 绑卡上传签约数据请求
 * @version 1.0.0
 * @date 2021/11/27
 */
@Data
public class BindCardUploadDataRequest extends BaseFileGwRequest {

    /**
     * 文件网关扩展表单字段
     */
    @NotNull(message = "extFormField不能为空")
    @Valid
    private BindCardUploadDataRequest.ExtFormField extFormField;

    @Data
    public static class ExtFormField {

        /**
         * 签约文件名
         */
        @NotBlank(message = "signFileName不能为空")
        private String signFileName;

        /**
         * 商户号
         */
        private String merchId;

    }
}
