package cn.caijiajia.payment.client.wrapper.filegw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 历史余额文件下载请求
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HisBalanceFileDownloadDataRequest extends BaseFileGwRequest {

    /**
     * 文件网关扩展表单字段
     */
    @NotNull(message = "extFormField不能为空")
    private HisBalanceFileDownloadDataRequest.ExtFormField extFormField;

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

        /**
         * 交易日期，yyyyMMdd
         */
        private String bizDateYMD;

    }
}
