package cn.caijiajia.channelcore.service.common.gray;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.integration.http.feign.card.CardNewDelegator;
import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.personas.PersonasDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserHashResp;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客户中心调用灰度控制
 */
@Service
public class CustomerCenterGrayService {
    @Autowired
    private CustomerCenterDelegator customerCenterDelegator;
    @Autowired
    private PersonasDelegator personasDelegator;
    @Autowired
    private CardNewDelegator cardNewDelegator;
    @Autowired
    private ConfigsUtil configsUtil;

    /**
     * 灰度查询userApplyInfo
     * @param channel
     * @param uid
     * @return
     */
    public List<UserApplyInfoResp> getUserApplyInfo(String channel,String uid){
        if(inGray(channel)){
            return customerCenterDelegator.getUserApplyInfo(uid);
        }else {
            return personasDelegator.getUserApplyInfo(uid);
        }
    }

    /**
     * 灰度切换getUserHashByMd5
     * @param channel 渠道
     * @param md5 md5
     * @param type type
     * @param uid uid
     * @return UserHashResp
     */
    public UserHashResp getUserHashByMd5(String channel, String md5, String  type,String uid){
        if(inGray(channel)){
            return customerCenterDelegator.getUserHashByMd5(md5,type,uid);
        }else {
            return personasDelegator.getUserHashByMd5(md5,type);
        }
    }

    /**
     * 查询用户信息
     * @param channel channel
     * @param customerInfoListReq customerInfoListReq
     * @return 用户信息
     */
    public List<CustomerInfoRes> queryCustomerInfoList(String channel, CustomerInfoListReq customerInfoListReq){
        if(inGray(channel)){
            return customerCenterDelegator.queryCustomerInfoList(customerInfoListReq);
        }else {
            return personasDelegator.queryCustomerInfoList(customerInfoListReq);
        }
    }

    /**
     * 按md5类型查询card实名认证信息
     * @param channel channel
     * @param md5 md5
     * @param type type
     * @param uid uid
     * @return UserCertificateHashResp
     */
    public UserCertificateHashResp getUserCertificateHashByMd5(String channel,String md5, String type,String uid){
        if(inGray(channel)){
            return customerCenterDelegator.getUserCertificateHashByMd5(md5,type,uid);
        }else {
            return cardNewDelegator.getUserCertificateHashByMd5(md5,type);
        }
    }

    /**
     * 获取用户实名信息
     * @param channel channel
     * @param md5 md5
     * @param type type
     * @return UserRealInfo
     */
    public UserRealInfo getUserInfoByCertInfo(String channel,String md5, Integer type){
        if(inGray(channel)){
            return customerCenterDelegator.getUserInfoByCertInfo(md5,type);
        }else {
            return cardNewDelegator.getUserInfoByCertInfo(md5,type);
        }
    }

    /**
     * 获取用户实名信息
     * @param channel channel
     * @param uid uid
     * @return UserRealInfo
     */
    public UserRealInfo getUserInfoByUid(String channel, String uid){
        if(inGray(channel)){
            return customerCenterDelegator.getUserRealInfoByUid(uid);
        }else {
            return cardNewDelegator.getUserInfoByUid(uid);
        }
    }

    /**
     * 查询卡信息
     * @param channel channel
     * @param uid uid
     * @param cardId cardId
     * @return CardWrapper
     */
    public CardWrapper getCardByCardId(String channel,String uid, String cardId){
        if(inGray(channel)){
            return customerCenterDelegator.getCardByCardId(uid,cardId);
        }else {
            return cardNewDelegator.getCard(cardId);
        }
    }

    public CardWrapper getCardByCardNo(String channel,String cardNo,String uid,Boolean withPre){
        if(inGray(channel)){
            return customerCenterDelegator.getCardByCardNo(cardNo,uid,withPre);
        }else {
            return cardNewDelegator.getCardByCardNo(cardNo,uid,withPre);
        }
    }

    private boolean inGray(String channel){
        if(StringUtils.isBlank(channel)){
            //有一些获取不到channel的场景先调用旧接口
            return false;
        }
        return configsUtil.commonInGray(CommonGraySwitch.CUSTOMERCENTER_INTERFACE_SWITCH,channel, Constants.BLANK);
    }
}
