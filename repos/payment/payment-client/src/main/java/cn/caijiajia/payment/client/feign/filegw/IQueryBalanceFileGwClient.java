package cn.caijiajia.payment.client.feign.filegw;

import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataResponse;

/** 查询余额业务（和文件网关交互）
 */
public interface IQueryBalanceFileGwClient {

    HisBalanceFileDownloadDataResponse downloadSignResult(HisBalanceFileDownloadDataRequest hisBalanceFileDownloadDataRequest);

}
