package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ElectronicBillDownloadRequest
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicBillDownloadRequest extends BasePayGwRequest {

    private GwParam gwParam;


    /**
     * 回单下载参数
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GwParam {

        /**
         * 回单日期
         */
        private String billDate;

        /**
         * 回单文件下载 url
         */
        private String fileUrl;

        /**
         * 下载目标桶
         */
        private String bucketName;

        /**
         * 回单文件名
         */
        private String fileName;

    }

}
