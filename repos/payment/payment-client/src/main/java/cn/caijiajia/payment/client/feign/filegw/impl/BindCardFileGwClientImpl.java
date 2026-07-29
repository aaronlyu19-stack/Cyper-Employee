package cn.caijiajia.payment.client.feign.filegw.impl;

import cn.caijiajia.payment.client.feign.filegw.FileGatewayAdaptor;
import cn.caijiajia.payment.client.feign.filegw.IBindCardFileGwClient;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataResponse;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataResponse;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @version 1.0.0
 * @date 2021/12/5
 */
@Component
public class BindCardFileGwClientImpl implements IBindCardFileGwClient {

    @Autowired
    private FileGatewayAdaptor fileGatewayAdaptor;

    @Autowired
    private PayPropertyValidator validator;

    @Override
    public BindCardUploadDataResponse uploadSignFile(BindCardUploadDataRequest bindCardUploadDataRequest) {
        validator.validate(bindCardUploadDataRequest);
        return fileGatewayAdaptor.sendMsg(
                bindCardUploadDataRequest.getThirdPartyChannel().name(),
                bindCardUploadDataRequest.getBizTypeEnumV2(),
                bindCardUploadDataRequest.getSrcFilePathId(),
                JSONObject.toJSONString(bindCardUploadDataRequest.getExtFormField()),
                BindCardUploadDataResponse.class);
    }

    @Override
    public BindCardDownloadDataResponse downloadSignResult(BindCardDownloadDataRequest bindCardDownloadDataRequest) {
        validator.validate(bindCardDownloadDataRequest);
        return fileGatewayAdaptor.sendMsg(
                bindCardDownloadDataRequest.getThirdPartyChannel().name(),
                bindCardDownloadDataRequest.getBizTypeEnumV2(),
                bindCardDownloadDataRequest.getSrcFilePathId(),
                JSONObject.toJSONString(bindCardDownloadDataRequest.getExtFormField()),
                BindCardDownloadDataResponse.class);
    }
}
