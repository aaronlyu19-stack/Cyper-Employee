package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl.util.LoanCoreAdapterBuilder;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取ProductSubCd，其中包含ProductCd和ProductGroupCd的所有所需信息
 * 注：底层接口已废弃，暂无新的实现
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherTnqBillInfoImpl implements IBizCacheService<TnqBillGatherReq, TnqBillInfo> {

    @Autowired
    protected LoanCoreService loanCoreService;

    @Override
    public TnqBillInfo fetch(TnqBillGatherReq tnqBillGatherReq) {
        TNQBillRespFeign tnqBillRespFeign = loanCoreService.queryTnqBill(tnqBillGatherReq.getUid(), tnqBillGatherReq.getStageOrderNo());
        if (tnqBillRespFeign == null || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            return null;
        }
        return LoanCoreAdapterBuilder.buildTnqBillInfo(tnqBillRespFeign.getLoanList().get(0));
    }


    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.TNQ_BILL;
    }
}
