package cn.caijiajia.channelcore.integration.http.feign.customercenter;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerHashFeignClientProxy;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserHashResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@Slf4j
public class CustomerCenterDelegator {
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private CustomerHashFeignClientProxy customerHashFeignClientProxy;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private CustomerFeignClient customerFeignClient;

    /**
     * 查询客户主要信息
     *
     * @param uid 用户id
     * @return CustomerMainDto
     */
    public CustomerMainDto queryMainInfo(String uid) {
        final ResponseData<CustomerMainDto> customerMainDtoResponseData = customerFeignClient.queryMainInfo(uid);
        if (customerMainDtoResponseData != null && customerMainDtoResponseData.isSuccess()) {
            return customerMainDtoResponseData.getData();
        }
        return null;
    }

    /**
     * 查询userApplyInfo
     * @param uid uid
     * @return List<UserApplyInfoResp>
     */
    public List<UserApplyInfoResp> getUserApplyInfo(String uid){
        UserApplyInfoReq req = UserApplyInfoReq.builder().uid(uid).build();
        return customerFeignClientProxy.getUserApplyInfo(req);
    }

    /**
     * getUserHashByMd5
     * @param md5 md5
     * @param type type
     * @param uid uid
     * @return UserHashResp
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_PERSONAS_AUTH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserHashResp getUserHashByMd5(String md5, String  type, String uid){
        if(StringUtils.isBlank(md5)) return null;
        List<UserHashResp> userHashRespList = customerHashFeignClientProxy.getUserHashByMd5(md5,type,uid);
        if(CollectionUtils.isNotEmpty(userHashRespList)){
            return userHashRespList.stream().max(Comparator.comparing(UserHashResp::getUpdatedAt)).orElse(null);
        }else{
            return null;
        }
    }

    /**
     * 查询用户信息
     * @param customerInfoListReq customerInfoListReq
     * @return 用户信息
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_CUSTOMER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public List<CustomerInfoRes> queryCustomerInfoList(CustomerInfoListReq customerInfoListReq){
        return customerFeignClientProxy.queryCustomerInfoList(customerInfoListReq);
    }

    /**
     * 按md5类型查询card实名认证信息
     * @param md5 md5
     * @param type type
     * @param uid uid
     * @return UserCertificateHashResp
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_CARD_AUTH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserCertificateHashResp getUserCertificateHashByMd5(String md5, String type, String uid){
        return customerHashFeignClientProxy.getUserCertificateHashByMd5(md5,type,uid);
    }

    /**
     * 获取用户实名信息
     * @param md5 md5
     * @param type type
     * @return UserRealInfo
     */
    public UserRealInfo getUserInfoByCertInfo(String md5, Integer type){
        return customerFeignClientProxy.getUserRealInfoByCertInfo(md5,type);
    }

    /**
     * 获取用户实名信息
     * @param uid uid
     * @return UserRealInfo
     */
    public UserRealInfo getUserRealInfoByUid(String uid){
        return customerFeignClientProxy.getUserRealInfoByUid(uid);
    }

    /**
     * 查询卡信息
     * @param uid uid
     * @param cardId cardId
     * @return CardWrapper
     */
    public CardWrapper getCardByCardId(String uid, String cardId){
        return customerCardFeignClientProxy.getCardByCardId(uid,cardId);
    }

    /**
     * getCardByCardNo
     * @param cardNo cardNo
     * @param uid uid
     * @param withPre withPre
     * @return CardWrapper
     */
    public CardWrapper getCardByCardNo(String cardNo, String uid, Boolean withPre){
        return customerCardFeignClientProxy.getCardByCardNo(cardNo,uid,withPre, false);
    }
}
