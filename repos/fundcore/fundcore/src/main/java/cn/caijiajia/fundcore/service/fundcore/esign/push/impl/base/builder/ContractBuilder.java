package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.HashMap;
import java.util.Map;

/**
 * 构造参数接口
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 11:49
 * @Version 1.0
 **/
public interface ContractBuilder {

    /**
     * 构造参数
     *
     * @param uid
     * @param orderNo
     * @param exts
     * @return
     */
    Map<String, Object> build(String uid, String orderNo, Map<String, Object> exts);

    default Map<String, Object> build(LendTransBo lendTransBo) {
        return new HashMap();
    }

    default Map<String, Object> build(LendTransBo lendTransBo, String templateCode) {
        return new HashMap<>();
    }

    default Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        return new HashMap<>();
    }

    default Map<String, String> build(ContractReq contractReq) {
        return contractReq.getParams();
    }
}
