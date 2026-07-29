package cn.caijiajia.payment.client.feign.filegw;

import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataResponse;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataResponse;

/** 绑卡业务（和文件网关交互）
 * @version 1.0.0
 * @date 2021/12/3
 */
public interface IBindCardFileGwClient {
    /**
     * 上传签约文件
     * @param bindCardUploadDataRequest 签约请求
     * @return 上传结果
     */
    BindCardUploadDataResponse uploadSignFile(BindCardUploadDataRequest bindCardUploadDataRequest);

    /**
     * 下载签约结果
     * @param bindCardDownloadDataRequest 下载请求
     * @return 下载结果
     */
    BindCardDownloadDataResponse downloadSignResult(BindCardDownloadDataRequest bindCardDownloadDataRequest);

}
