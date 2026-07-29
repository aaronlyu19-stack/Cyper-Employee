package cn.caijiajia.payment.client.feign.filegw.impl;

import cn.caijiajia.payment.client.feign.filegw.FileGatewayAdaptor;
import cn.caijiajia.payment.client.feign.filegw.IQueryBalanceFileGwClient;
import cn.caijiajia.payment.client.wrapper.filegw.BaseFileGwRequest;
import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataResponse;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class QueryBalanceFileGwClientImpl implements IQueryBalanceFileGwClient {

    @Autowired
    private FileGatewayAdaptor fileGatewayAdaptor;

    @Override
    public HisBalanceFileDownloadDataResponse downloadSignResult(HisBalanceFileDownloadDataRequest hisBalanceFileDownloadDataRequest) {
        Args.notBlank(hisBalanceFileDownloadDataRequest.getInterfaceId(), "interfaceId");

        BaseFileGwRequest baseFileGwRequest = new BaseFileGwRequest();
        baseFileGwRequest.setInterfaceId(hisBalanceFileDownloadDataRequest.getInterfaceId());
        HisBalanceFileDownloadDataRequest.ExtFormField extFormField = hisBalanceFileDownloadDataRequest.getExtFormField();
        baseFileGwRequest.setReqJsonStr(JSONObject.toJSONString(extFormField));

        return fileGatewayAdaptor.sendMsgV2(baseFileGwRequest,
                HisBalanceFileDownloadDataResponse.class);
    }
}
