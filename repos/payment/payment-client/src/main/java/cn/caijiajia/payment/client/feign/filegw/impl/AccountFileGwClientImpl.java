package cn.caijiajia.payment.client.feign.filegw.impl;

import cn.caijiajia.payment.client.feign.filegw.FileGatewayAdaptor;
import cn.caijiajia.payment.client.feign.filegw.IAccountFileGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountFileRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountFileResp;
import cn.caijiajia.payment.client.wrapper.filegw.BaseFileGwRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountPayGwConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 账户文件网关
 *
 * @author: wuqingwu
 * @create: 2025/05/13 15:28
 */
@Component
public class AccountFileGwClientImpl implements IAccountFileGwClient {

    @Autowired
    private FileGatewayAdaptor fileGatewayAdaptor;

    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * 文件上传
     *
     * @param accountFileRequest 文件上传请求
     * @return 文件上传结果信息
     */
    @Override
    public AccountFileResp uploadFile(AccountFileRequest accountFileRequest) {

        // 填充文件网关相关系统参数
        fullGwConfig(accountFileRequest, AccountPayGwConfig.FILE_GW_UPLOAD_FILE);
        // 网关请求业务参数
        accountFileRequest.setReqJsonStr(JSON.toJSONString(accountFileRequest.getExtFormField()));
        return fileGatewayAdaptor.sendMsgV2(accountFileRequest, AccountFileResp.class);
    }

    /**
     * 填充文件网关相关系统参数
     *
     * @param baseFileGwRequest 文件网管相关参数
     * @param scene             场景
     */
    private void fullGwConfig(BaseFileGwRequest baseFileGwRequest, String scene) {
        AccountPayGwConfig.PayGwConfig payGwConfig = paymentConfigs.getAccountPayGwConfig().getPayGwConfig(baseFileGwRequest.getThirdPartyChannel(), scene);
        if (payGwConfig == null
                || StringUtils.isBlank(payGwConfig.getInterfaceId())) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.FILE_UPLOAD_GATEWAY_CONFIG_NOT_EXIST_ERROR, String.format(ErrorRspCodeEnum.FILE_UPLOAD_GATEWAY_CONFIG_NOT_EXIST_ERROR.getMsg(), scene));
        }

        // 文件网关接口id
        baseFileGwRequest.setInterfaceId(payGwConfig.getInterfaceId());
    }
}
