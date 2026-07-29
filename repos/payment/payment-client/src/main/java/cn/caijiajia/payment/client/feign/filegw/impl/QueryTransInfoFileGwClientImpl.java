package cn.caijiajia.payment.client.feign.filegw.impl;

import cn.caijiajia.payment.client.feign.filegw.FileGatewayAdaptor;
import cn.caijiajia.payment.client.feign.filegw.IQueryTransInfoFileGwClient;
import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadRequest;
import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadResponse;
import cn.caijiajia.payment.client.wrapper.filegw.BaseFileGwRequest;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 使用文件网关方式同步交易明细信息
 * @date: 2024-06-20
 */
@Service
public class QueryTransInfoFileGwClientImpl implements IQueryTransInfoFileGwClient {

    /**
     * 文件网关代理器
     */
    @Autowired
    private FileGatewayAdaptor fileGatewayAdaptor;

    /**
     * 下载交易明细文件
     *
     * @param accountTransInfoFileDownloadRequest 交易明细文件下载请求
     * @return 交易明细文件对应路径信息
     */
    @Override
    public AccountTransInfoFileDownloadResponse downloadTransInfoFile(AccountTransInfoFileDownloadRequest accountTransInfoFileDownloadRequest) {
        Args.notBlank(accountTransInfoFileDownloadRequest.getInterfaceId(), "interfaceId");

        BaseFileGwRequest baseFileGwRequest = new BaseFileGwRequest();
        baseFileGwRequest.setInterfaceId(accountTransInfoFileDownloadRequest.getInterfaceId());
        AccountTransInfoFileDownloadRequest.ExtFormField extFormField = accountTransInfoFileDownloadRequest.getExtFormField();
        baseFileGwRequest.setReqJsonStr(JSONObject.toJSONString(extFormField));
        // 调用文件网关下载文件接口
        return fileGatewayAdaptor.sendMsgV2(baseFileGwRequest, AccountTransInfoFileDownloadResponse.class);
    }
}
