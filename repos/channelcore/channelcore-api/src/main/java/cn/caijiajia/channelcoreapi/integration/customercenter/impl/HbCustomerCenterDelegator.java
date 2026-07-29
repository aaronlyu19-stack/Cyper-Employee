package cn.caijiajia.channelcoreapi.integration.customercenter.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.convertor.CustomerMapping;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseCheckInfoBo;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用客户中心应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbCustomerCenterDelegator extends BaseHbDelegator implements ICustomerCenterDelegator {
    @Autowired
    private CustomerFeignClient customerFeignClient;
    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_PERSONAS_ERROR.getMsg();
    }

    @Override
    public CustomerHashBO getUserHashByMd5(String md5, HashType type) {
        return super.apply(() -> {
            if (StringUtils.isBlank(md5)) {
                return null;
            }
            final HashTypeEnum hashTypeEnum = HashTypeEnum.valueOf(type.name());
            final ResponseData<List<CustomerHashDto>> userHashByMd5 = customerFeignClient.getUserHashByMd5(md5, hashTypeEnum.getType());
            if (userHashByMd5 != null && userHashByMd5.isSuccess() && CollectionUtils.isNotEmpty(userHashByMd5.getData())) {
                return userHashByMd5.getData().stream()
                        .filter(customerHashDto -> StringUtils.isNotBlank(customerHashDto.getUid()) && !StringUtils.startsWithIgnoreCase(customerHashDto.getUid(), "jxd"))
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
        return getUserHashByMd5(md5, type);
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
    	return null;
    }

    @Override
    public List<CustomerMainBO> queryCustomerMainByIdNos(List<String> idNoList) {
        if (CollectionUtils.isEmpty(idNoList)) {
            return new ArrayList<>();
        }
        return super.apply(() -> {
            ResponseData<List<CustomerInfoDto>> responseData = customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder()
                    .certificateNos(idNoList)
                    .build());
            if (responseData != null && responseData.isSuccess() && CollectionUtils.isNotEmpty(responseData.getData())) {
                return responseData.getData().stream()
                        .filter(it -> it != null && it.getCustomerMainDto() != null)
                        .map(CustomerInfoDto::getCustomerMainDto)
                        .map(CustomerMapping.INSTANCE::convertCustomerMainBO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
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

    /**
     * 根据卡号查询银行卡信息
     *
     * @param cardNo 卡号
     * @return 银行卡对象
     */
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
    	return null;
    }

    @Override
    public UserCloseCheckInfoBo checkCloseUser(String uid) {
        return null;
    }

    @Override
    public void closeUser(String uid) {
    }
}
