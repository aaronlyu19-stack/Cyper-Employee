package cn.caijiajia.payment.client.feign.filegw;

import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadRequest;
import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadResponse;

/**
 * 查询交易明细信息（和文件网关交互）
 * @date: 2024-06-20
 */
public interface IQueryTransInfoFileGwClient {

    /**
     * 下载交易明细文件
     *
     * @param accountTransInfoFileDownloadRequest 交易明细文件下载请求
     * @return 交易明细文件对应路径信息
     */
    AccountTransInfoFileDownloadResponse downloadTransInfoFile(AccountTransInfoFileDownloadRequest accountTransInfoFileDownloadRequest);

}
