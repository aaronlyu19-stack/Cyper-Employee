package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.StageOrderAdaptInfoGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizFieldAdapter {

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    public void fixField(StageOrderAdaptInfoGatherReq req) {
        req.setUserAccType(fixByBank(req.getUserAccType(), req.getBank()));
    }

    public void fixField(UserAccountIntegrationGatherReq req) {
        req.setUserAccType(fixByProductCd(req.getUserAccType(), req.getProductCd()));
    }

    public void fixField(UserAccountGatherReq req) {
        req.setUserAccType(fixByProductCd(req.getUserAccType(), req.getProductCd()));
    }

    private UserAccTypeCode fixByProductCd(UserAccTypeCode userAccType, String productCd) {
        if (userAccType != null) {
            return userAccType;
        }
        LELog.warn(log, null, () -> LogPayLoad.of("自动修复userAccType不存在异常, 基于ProductCd修复", productCd));
        userAccType = productCd == null ? UserAccTypeCode.LIGHT_ASSET : UserAccTypeCode.HEAVY_ASSET;
        printResultProductCd(userAccType, productCd);
        return userAccType;
    }

    private UserAccTypeCode fixByBank(UserAccTypeCode userAccType, String bank) {
        if (userAccType != null) {
            return userAccType;
        }
        LELog.warn(log, null, () -> LogPayLoad.of("自动修复userAccType不存在异常, 基于bank修复", bank));
        userAccType = facadeFundConfigClient.userAccTypeCode(bank);
        printResultBank(userAccType, bank);
        return userAccType;
    }

    private void printResultProductCd(UserAccTypeCode userAccType, String productCd) {
        LELog.warn(log, null, () -> LogPayLoad.of("自动修复userAccType不存在异常, 基于ProductCd修复, 修复结果", productCd, userAccType));
    }

    private void printResultBank(UserAccTypeCode userAccType, String bank) {
        LELog.warn(log, null, () -> LogPayLoad.of("自动修复userAccType不存在异常, 基于bank修复, 修复结果", bank, userAccType));
    }
}
