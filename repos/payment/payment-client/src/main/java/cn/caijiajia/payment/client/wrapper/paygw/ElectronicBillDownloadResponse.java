package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;

/**
 * ElectronicBillDownloadResponse
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicBillDownloadResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 下载后目标桶
     */
    private String bucket;

    /**
     * 下载后目标文件路径
     */
    private String filePath;

}
