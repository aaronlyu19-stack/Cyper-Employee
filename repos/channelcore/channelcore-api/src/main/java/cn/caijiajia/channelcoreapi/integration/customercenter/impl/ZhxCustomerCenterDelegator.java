package cn.caijiajia.channelcoreapi.integration.customercenter.impl;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.ShuheVpcEgressConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.convertor.CustomerMapping;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseCheckInfoBo;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.egressgateway.EgressGwFeignClient;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCloseActionReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerOperationFeignClient;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <strong>客户中心服务对象</strong>
 *
 * @author shaowei.duan
 */
@Component
public class ZhxCustomerCenterDelegator extends BaseZhxDelegator implements ICustomerCenterDelegator {
    @Autowired
    private CustomerFeignClient customerFeignClient;
    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;
    @Autowired
    private CustomerOperationFeignClient customerOperationFeignClient;

    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private EgressGwFeignClient egressGwFeignClient;

    @Override
    public CustomerHashBO getUserHashByMd5(String md5, HashType type) {
        return super.apply(() -> {
            if (StringUtils.isBlank(md5)) {
                return null;
            }
            final HashTypeEnum hashTypeEnum = HashTypeEnum.valueOf(type.name());
            final ResponseData<List<CustomerHashDto>> userHashByMd5 = customerFeignClient.getUserHashByMd5(md5, hashTypeEnum.getType());
            if (userHashByMd5 != null
                    && userHashByMd5.isSuccess()
                    && CollectionUtils.isNotEmpty(userHashByMd5.getData())) {
                return userHashByMd5.getData().stream()
                        .filter(customerHashDto -> StringUtils.isNotBlank(customerHashDto.getUid())
                                && !StringUtils.startsWithIgnoreCase(customerHashDto.getUid(), "jxd"))
                        .filter(customerHashDto -> customerHashDto.getUpdatedAt() != null)
                        .max(Comparator.comparing(CustomerHashDto::getUpdatedAt))
                        .map(CustomerMapping.INSTANCE::convertCustomerHashBO)
                        .orElse(null);
            }
            return null;
        });
    }

    @Override
    public CustomerHashBO getUserHashByMd5(String md5, HashType type, Indicator fromHb) {
        CustomerHashBO customerHashBO = getUserHashByMd5(md5, type);
        // 中禾信获取成功，优先返回
        if (customerHashBO != null && StringUtils.isNotBlank(customerHashBO.getUid())) {
            return customerHashBO;
        }
        // 中禾信获取失败，且支持从数禾获取，从数禾信获取
        if (Indicator.isTrue(fromHb)) {
            return getUserHashByMd5FromHb(md5, type);
        }
        return customerHashBO;
    }

    private CustomerHashBO getUserHashByMd5FromHb(String md5, HashType type) {
        return super.apply(() -> {
            if (StringUtils.isBlank(md5)) {
                return null;
            }
            final HashTypeEnum hashTypeEnum = HashTypeEnum.valueOf(type.name());
            final ResponseData<List<CustomerHashDto>> userHashByMd5 = this.invokeHbToGetUserHashByMd5(md5, hashTypeEnum);
            if (userHashByMd5 != null
                    && userHashByMd5.isSuccess()
                    && CollectionUtils.isNotEmpty(userHashByMd5.getData())) {
                return userHashByMd5.getData().stream()
                        .filter(customerHashDto -> StringUtils.isNotBlank(customerHashDto.getUid())
                                && !StringUtils.startsWithIgnoreCase(customerHashDto.getUid(), "jxd"))
                        .filter(customerHashDto -> customerHashDto.getUpdatedAt() != null)
                        .max(Comparator.comparing(CustomerHashDto::getUpdatedAt))
                        .map(CustomerMapping.INSTANCE::convertCustomerHashBO)
                        .orElse(null);
            }
            return null;
        });
    }

    private ResponseData<List<CustomerHashDto>> invokeHbToGetUserHashByMd5(String md5, HashTypeEnum hashType) {
        ShuheVpcEgressConfig shuheVpcEgressConfig = channelApiConfigs.getShuheVpcEgressConfig();
        if (shuheVpcEgressConfig == null) {
            shuheVpcEgressConfig = ShuheVpcEgressConfig.builder().build();
        }
        Map<String, String> requestParam = new HashMap<>(16);
        requestParam.put("md5", md5);
        requestParam.put("type", hashType.getType());
        ShuheVpcEgressConfig.CustomerCenterUrl customerCenterUrl = shuheVpcEgressConfig.getCustomerCenterUrl();
        String resp = egressGwFeignClient.getWithParams(
                shuheVpcEgressConfig.getEgressAlias(),
                String.format("%s%s", customerCenterUrl.getPath(), customerCenterUrl.getUserHashByMd5()),
                new HashMap<>(),
                requestParam
        );
        return JSON.parseObject(resp, new TypeReference<ResponseData<List<CustomerHashDto>>>() {
        });
    }

    @Override
    public CustomerMainBO queryMainInfo(String uid) {
        return super.apply(() -> {
            ResponseData<CustomerMainDto> responseData = customerFeignClient.queryMainInfo(uid);
            if (responseData != null && responseData.isSuccess() && responseData.getData() != null) {
                return CustomerMapping.INSTANCE.convertCustomerMainBO(responseData.getData());
            }
            return null;
        });
    }

    @Override
    public CustomerMainBO queryCustomerMainByIdNo(String idNo) {
        return super.apply(() -> {
            final ResponseData<CustomerInfoDto> responseData = customerFeignClient.queryInfo(CustomerQueryReq.builder()
                    .certificateNo(idNo)
                    .build());
            if (responseData != null && responseData.isSuccess() && responseData.getData() != null) {
                return CustomerMapping.INSTANCE.convertCustomerMainBO(responseData.getData().getCustomerMainDto());
            }
            return null;
        });
    }

    @Override
    public List<CardBO> getCardInfoList(String channel, String uid) {
        return super.apply(() -> {
            final ResponseData<List<CardWrapperResp>> responseData = customerCardFeignClient.getCardByUid(uid, null, Lists.newArrayList(channel), null, null);
            if (responseData != null && responseData.isSuccess() && CollectionUtils.isNotEmpty(responseData.getData())) {
                final List<CardWrapperResp> cardWrapperRespList = responseData.getData();
                return cardWrapperRespList.stream()
                        .filter(cardWrapperResp -> cardWrapperResp.getCardVo() != null)
                        .map(resp -> BindCardMapping.INSTANCE.convertCardInfo(resp.getCardVo()))
                        .collect(Collectors.toList());
            }
            return Lists.newArrayList();
        });
    }

    @Override
    public CardBO getCardInfoByCardNo(String cardNo) {
        return super.apply(() -> {
            ResponseData<CardWrapperResp> responseData = customerCardFeignClient.getCardByCardNo(cardNo, null, null, null, null);
            if (responseData != null && responseData.isSuccess() && responseData.getData() != null && responseData.getData().getCardVo() != null) {
                return BindCardMapping.INSTANCE.convertCardInfo(responseData.getData().getCardVo());
            }
            return null;
        });
    }

    @Override
    public CardBO pushCard(CardBO cardBO) {
        return super.apply(() -> {
            try {
                CardPutReq req = new CardPutReq();
                req.setUid(cardBO.getUid());
                req.setCardNo(cardBO.getCardNo());
                req.setMobile(cardBO.getMobile());
                req.setBizSerial(cardBO.getLendSerial());
                req.setCertificateNo(cardBO.getCertificateNo());
                req.setName(cardBO.getName());
                req.setChannel(cardBO.getChannel());
                req.setScene(cn.caijiajia.customercenter.base.enums.SceneEnum.LEND_BIND_CARD);
                req.setBindChannel(cardBO.getChannel());
                req.setCertificateType(1);
                req.setDataSource(cardBO.getChannel());
                req.setOperationType(CardChangeTypeEnum.BIND);
                req.setCardType(CardTypeEnum.DEBIT);
                ResponseData<CardPutResp> respCardPut = customerCardFeignClient.create(req);
                if (respCardPut != null && respCardPut.isSuccess()) {
                    cardBO.setCardId(respCardPut.getData().getCardId());
                } else {
                    log.warn("保存卡中心失败, 返回结果:{},{}", respCardPut.getCode(), respCardPut.getMessage());
                }
            } catch (Exception e) {
                log.error("保存卡中心系统异常", e);
                throw e;
            }
            return cardBO;
        });
    }

    @Override
    public UserCloseCheckInfoBo checkCloseUser(String uid) {
        return super.apply(() -> {
            ResponseData<CustomerCloseCheckResult> customerCloseCheckResultResponseData = customerOperationFeignClient.checkCloseCustomer(uid);
            CustomerCloseCheckResult result = customerCloseCheckResultResponseData.getData();
            UserCloseCheckInfoBo userCloseCheckInfoBo = CustomerMapping.INSTANCE.mapUserCloseCheckInfoBo(result);
            if (userCloseCheckInfoBo.getCheckResult() == Indicator.N) {
                List<String> reasons = userCloseCheckInfoBo.getCloseCheckItems().stream().filter(e -> !e.getPassed()).map(e -> e.getCloseCheckType().getDesc()).collect(Collectors.toList());
                String join = StringUtils.join(reasons, ",");
                userCloseCheckInfoBo.setMsg("用户注销校验失败：" + join);
            }
            return userCloseCheckInfoBo;
        });
    }

    @Override
    public void closeUser(String uid) {
        super.apply(() -> {
            CustomerCloseActionReq closeActionReq = CustomerCloseActionReq.builder().uid(uid).build();
            customerFeignClient.closeCustomerAction(closeActionReq);
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_PERSONAS_ERROR.getMsg();
    }

}
