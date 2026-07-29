package cn.caijiajia.channelcore.integration.http.feign.personas;

import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserHashResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * <pre>
 * 调用Personas应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/17
 */
@Slf4j
@Component("apiPersonasDelegator")
public class PersonasDelegator {

    @Autowired
    private PersonasFeignClient personasFeignClient;


    /**
     * 修改身份证地址
     *
     * @param uid
     * @param identAddress
     */
    public void updateUserApplyIdAddress(String uid, String identAddress) {
        UserApplyInfoSaveReq applyInfoSaveReq = new UserApplyInfoSaveReq();
        applyInfoSaveReq.setUid(uid);
        applyInfoSaveReq.setIdentAddress(identAddress);
        personasFeignClient.saveUserApplyInfo(applyInfoSaveReq);
    }

    /**
     * 查询userApplyInfo
     * @param uid uid
     * @return List<UserApplyInfoResp>
     */
    public List<UserApplyInfoResp> getUserApplyInfo(String uid){
        UserApplyInfoReq req = UserApplyInfoReq.builder().uid(uid).build();
        return personasFeignClient.getUserApplyInfo(req);
    }

    /**
     * getUserHashByMd5
     * @param md5 md5
     * @param type type
     * @return UserHashResp
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_PERSONAS_AUTH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserHashResp getUserHashByMd5(String md5, String  type){
        if(StringUtils.isBlank(md5)) return null;
        List<UserHashResp> userHashRespList = personasFeignClient.getUserHashByMd5(md5,type);
        if(CollectionUtils.isNotEmpty(userHashRespList)){
            return userHashRespList.stream().max(Comparator.comparing(UserHashResp::getUpdatedAt)).orElse(null);
        }else{
            return null;
        }
    }

    /**
     * 查询客户信息
     * @param customerInfoListReq customerInfoListReq
     * @return List<CustomerInfoRes>
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_CUSTOMER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public List<CustomerInfoRes> queryCustomerInfoList(CustomerInfoListReq customerInfoListReq){
        return personasFeignClient.queryCustomerInfoList(customerInfoListReq);
    }

}
