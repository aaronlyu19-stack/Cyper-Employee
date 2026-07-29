package cn.caijiajia.payment.client.wrapper.filegw;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 绑卡下载签约结果请求
 * @version 1.0.0
 * @date 2021/11/27
 */
@Data
public class BindCardDownloadDataRequest extends BaseFileGwRequest {

    /**
     * 文件网关扩展表单字段
     */
    @NotNull(message = "extFormField不能为空")
    private BindCardDownloadDataRequest.ExtFormField extFormField;

    @Data
    public static class ExtFormField{

        /**
         * 签约结果文件地址
         */
        @NotBlank(message = "resultFileOSSPath不能为空")
        private String resultFileOSSPath;

        /**
         * 商户号
         */
        private String merchId;

    }
}
