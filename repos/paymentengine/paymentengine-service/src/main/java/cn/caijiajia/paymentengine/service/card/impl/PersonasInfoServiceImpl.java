package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.feign.impl.PersonasClient;
import cn.caijiajia.paymentengine.service.card.IPersonasInfoService;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/13 14:30
 */
@Service
@Slf4j
public class PersonasInfoServiceImpl implements IPersonasInfoService {

    @Autowired
    private PersonasClient personasClient;

    @Override
    public UserApplyInfoResp getUserApplyInfoByUid(String uid) {
        return personasClient.getUserApplyInfoByUid(uid);
    }
}
