package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.raisecredit.feignclient.RaisecreditFeignclient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/17 16:52
 */
@Service
public class RaiseCreditFeignClient {


    @Autowired
    private RaisecreditFeignclient raisecreditFeignclient;

    public AuditStatusResp selectAuditStatus(String uid){
        return raisecreditFeignclient.selectAuditStatus(uid);
    }

}
