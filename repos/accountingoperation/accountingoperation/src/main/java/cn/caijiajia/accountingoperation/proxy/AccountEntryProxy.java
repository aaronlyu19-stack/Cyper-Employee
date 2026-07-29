package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountentry.feignclient.AccountEntryFeignDelegator;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author : wangzhicheng
 * @create 2023/7/13 3:22 PM
 */
@Slf4j
@Service
public class AccountEntryProxy {
    @Autowired
    private AccountEntryFeignDelegator accountEntryFeignDelegator;

    public InputStream downloadFile(String attachmentId) throws IOException {
        Response response = accountEntryFeignDelegator.download(attachmentId);
        Response.Body body = response.body();
        return body.asInputStream();
    }
}
