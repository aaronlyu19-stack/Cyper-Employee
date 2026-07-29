package cn.caijiajia.payment.client.feign.personas.impl;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.payment.client.feign.personas.IPersonasClient;
import cn.caijiajia.payment.client.wrapper.personas.UserInfoReq;
import cn.caijiajia.payment.client.wrapper.personas.UserInfoResp;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PersonasClientImpl implements IPersonasClient {

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Override
    public List<UserInfoResp> getUserApplyInfo(UserInfoReq userInfoReq) {
        Args.notNull(userInfoReq, "userInfoReq");

        UserApplyInfoReq userApplyInfoReq = UserInfoReq.convert2UserApplyInfoReq(userInfoReq);

        List<UserApplyInfoResp> userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);

        if (CollectionUtils.isEmpty(userApplyInfoRespList)) {
            return Lists.newArrayList();
        }
        List<UserInfoResp> userInfoRespList = userApplyInfoRespList.stream()
                .map(UserInfoResp::convertUserApplyInfoResp2This)
                .collect(Collectors.toList());
        return userInfoRespList;
    }


}
