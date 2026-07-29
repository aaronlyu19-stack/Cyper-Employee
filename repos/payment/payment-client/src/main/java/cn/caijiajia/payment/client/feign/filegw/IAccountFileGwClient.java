package cn.caijiajia.payment.client.feign.filegw;

import cn.caijiajia.payment.client.wrapper.account.AccountFileRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountFileResp;

/**
 * 账户文件网关
 *
 * @author: wuqingwu
 * @create: 2025/05/13 15:28
 */
public interface IAccountFileGwClient {

    /**
     * 文件上传
     *
     * @param accountFileRequest 文件上传请求
     * @return 文件上传结果信息
     */
    AccountFileResp uploadFile(AccountFileRequest accountFileRequest);
}
