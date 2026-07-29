package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.account.*;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountPayGwConfig;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 账户管理
 *
 * @author: wuqingwu
 * @create: 2025/05/09 15:26
 */
@Service
public class AccountManagePayGwClientImpl implements IAccountManagePayGwClient {


    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Override
    public UploadAccountResponse uploadFile(UploadAccountRequest uploadAccountRequest) {

        Args.notNull(uploadAccountRequest, "uploadAccountRequest");

        refreshGwConfig(uploadAccountRequest,AccountPayGwConfig.UPLOAN_FILE);

        Args.notBlank(uploadAccountRequest.getAppId(), "uploadAccountRequest.getAppId");
        Args.notBlank(uploadAccountRequest.getInterfaceId(), "uploadAccountRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(uploadAccountRequest.getAppId())
                .interfaceId(uploadAccountRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(uploadAccountRequest))
                .build();
        UploadAccountResponse uploadAccountResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, UploadAccountResponse.class);

        if (Objects.isNull(uploadAccountResponse)) {
            uploadAccountResponse = new UploadAccountResponse();
            uploadAccountResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return uploadAccountResponse;
    }


    @Override
    public ApplyOpenAccountResponse applyOpenAccount(ApplyOpenAccountRequest applyOpenAccountRequest) {
        Args.notNull(applyOpenAccountRequest, "applyOpenAccountRequest");

        refreshGwConfig(applyOpenAccountRequest,AccountPayGwConfig.APPLY_OPEN_ACCOUNT);

        Args.notBlank(applyOpenAccountRequest.getAppId(), "applyOpenAccountRequest.getAppId");
        Args.notBlank(applyOpenAccountRequest.getInterfaceId(), "applyOpenAccountRequest.getInterfaceId");



        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(applyOpenAccountRequest.getAppId())
                .interfaceId(applyOpenAccountRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(applyOpenAccountRequest))
                .build();
        ApplyOpenAccountResponse applyOpenAccountResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, ApplyOpenAccountResponse.class);

        if (Objects.isNull(applyOpenAccountResponse)) {
            applyOpenAccountResponse = new ApplyOpenAccountResponse();
            applyOpenAccountResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return applyOpenAccountResponse;
    }

    @Override
    public ApplyOpenAccountResponse secondOpenAccount(SecondOpenAccountRequest secondOpenAccountRequest) {
        Args.notNull(secondOpenAccountRequest, "secondOpenAccountRequest");

        refreshGwConfig(secondOpenAccountRequest,AccountPayGwConfig.SECOND_OPEN_ACCOUNT);

        Args.notBlank(secondOpenAccountRequest.getAppId(), "secondOpenAccountRequest.getAppId");
        Args.notBlank(secondOpenAccountRequest.getInterfaceId(), "secondOpenAccountRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(secondOpenAccountRequest.getAppId())
                .interfaceId(secondOpenAccountRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(secondOpenAccountRequest))
                .build();
        ApplyOpenAccountResponse applyOpenAccountResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, ApplyOpenAccountResponse.class);

        if (Objects.isNull(applyOpenAccountResponse)) {
            applyOpenAccountResponse = new ApplyOpenAccountResponse();
            applyOpenAccountResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return applyOpenAccountResponse;
    }

    @Override
    public ApplyOpenAccountResponse queryOpenAccount(QueryOpenAccountRequest queryOpenAccountRequest) {
        Args.notNull(queryOpenAccountRequest, "queryOpenAccountRequest");

        refreshGwConfig(queryOpenAccountRequest,AccountPayGwConfig.QUERY_OPEN_RESULT);

        Args.notBlank(queryOpenAccountRequest.getAppId(), "queryOpenAccountRequest.getAppId");
        Args.notBlank(queryOpenAccountRequest.getInterfaceId(), "queryOpenAccountRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(queryOpenAccountRequest.getAppId())
                .interfaceId(queryOpenAccountRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(queryOpenAccountRequest))
                .build();
        ApplyOpenAccountResponse applyOpenAccountResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, ApplyOpenAccountResponse.class);

        if (Objects.isNull(applyOpenAccountResponse)) {
            applyOpenAccountResponse = new ApplyOpenAccountResponse();
            applyOpenAccountResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return applyOpenAccountResponse;
    }

    @Override
    public AccountVerifyResponse accountVerify(AccountVerifyRequest accountVerifyRequest) {
        Args.notNull(accountVerifyRequest, "accountVerifyRequest");

        refreshGwConfig(accountVerifyRequest,AccountPayGwConfig.ACCOUNT_VERIFY);

        Args.notBlank(accountVerifyRequest.getAppId(), "accountVerifyRequest.getAppId");
        Args.notBlank(accountVerifyRequest.getInterfaceId(), "accountVerifyRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(accountVerifyRequest.getAppId())
                .interfaceId(accountVerifyRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(accountVerifyRequest))
                .build();
        AccountVerifyResponse accountVerifyResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, AccountVerifyResponse.class);

        if (Objects.isNull(accountVerifyResponse)) {
            accountVerifyResponse = new AccountVerifyResponse();
            accountVerifyResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            accountVerifyResponse.setThirdPartyMessage(TransResultStatus.UNKNOWN.name());
        }
        return accountVerifyResponse;
    }

    @Override
    public AccountBalanceResponse queryAccountBalance(AccountBalanceRequest accountBalanceRequest) {
        Args.notNull(accountBalanceRequest, "accountBalanceRequest");

        refreshGwConfig(accountBalanceRequest,AccountPayGwConfig.QUERY_ACCOUNT_BALANCE);

        Args.notBlank(accountBalanceRequest.getAppId(), "accountBalanceRequest.getAppId");
        Args.notBlank(accountBalanceRequest.getInterfaceId(), "accountBalanceRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(accountBalanceRequest.getAppId())
                .interfaceId(accountBalanceRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(accountBalanceRequest))
                .build();
        AccountBalanceResponse accountBalanceResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, AccountBalanceResponse.class);

        if (Objects.isNull(accountBalanceResponse)) {
            accountBalanceResponse = new AccountBalanceResponse();
            accountBalanceResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            accountBalanceResponse.setThirdPartyMessage(TransResultStatus.UNKNOWN.name());
        }
        //可用金额 = 账户余额 - 冻结金额
        accountBalanceResponse.setAvailableAmount(ObjectUtils.defaultIfNull(accountBalanceResponse.getAccountBalance(),0L) - ObjectUtils.defaultIfNull(accountBalanceResponse.getFrozenBalance(),0L));
        return accountBalanceResponse;
    }

    /**
     * 查询账户交易
     *
     * @param accountTransRequest 账户交易查询请求
     * @return 交易信息
     */
    @Override
    public AccountTransResponse queryAccountTrans(AccountTransRequest accountTransRequest) {
        Args.notNull(accountTransRequest, "accountTransRequest");

        refreshGwConfig(accountTransRequest,AccountPayGwConfig.QUERY_ACCOUNT_TRANS);

        Args.notBlank(accountTransRequest.getAppId(), "accountTransRequest.getAppId");
        Args.notBlank(accountTransRequest.getInterfaceId(), "accountTransRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(accountTransRequest.getAppId())
                .interfaceId(accountTransRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(accountTransRequest))
                .build();
        AccountTransResponse accountTransResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, AccountTransResponse.class);

        if (Objects.isNull(accountTransResponse)) {
            accountTransResponse = new AccountTransResponse();
            accountTransResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            accountTransResponse.setThirdPartyMessage(TransResultStatus.UNKNOWN.name());
        }
        return accountTransResponse;
    }

    /**
     * 修改账户
     *
     * @param updateAccountRequest 修改账户请求
     * @return 更改结果
     */
    @Override
    public AccountVerifyResponse updateAccount(UpdateAccountRequest updateAccountRequest) {
        Args.notNull(updateAccountRequest, "updateAccountRequest");

        refreshGwConfig(updateAccountRequest,AccountPayGwConfig.APPLY_UPDATE_ACCOUNT);

        Args.notBlank(updateAccountRequest.getAppId(), "updateAccountRequest.getAppId");
        Args.notBlank(updateAccountRequest.getInterfaceId(), "updateAccountRequest.getInterfaceId");


        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(updateAccountRequest.getAppId())
                .interfaceId(updateAccountRequest.getInterfaceId())
                .reqJsonStr(JSON.toJSONString(updateAccountRequest))
                .build();
        AccountVerifyResponse accountVerifyResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, AccountVerifyResponse.class);

        if (Objects.isNull(accountVerifyResponse)) {
            accountVerifyResponse = new AccountVerifyResponse();
            accountVerifyResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            accountVerifyResponse.setThirdPartyMessage(TransResultStatus.UNKNOWN.name());
        }
        return accountVerifyResponse;
    }

    /**
     * 添加网关配置信息
     * @param basePayGwRequest 请求对象
     * @param scene 场景
     */
    private void refreshGwConfig(BasePayGwRequest basePayGwRequest,String scene) {
        AccountPayGwConfig.PayGwConfig payGwConfig = paymentConfigs.getAccountPayGwConfig().getPayGwConfig(basePayGwRequest.getThirdPartyChannel(), scene);
        basePayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());
        basePayGwRequest.setAppId(payGwConfig.getAppId());
    }
}
