package cn.caijiajia.hbloandeal.service.lendv2.component;

import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import lombok.extern.slf4j.Slf4j;

/**
 * LendResolverLogInterceptor - log
 *
 * @author: huang_jiangling
 * @date: 2019/12/5
 **/
@Slf4j
public class TryLendResolverLogInterceptor implements LendResolverInterceptor<TryLendV2Req, TryLendV2Resp> {

    @Override
    public void preProcess(String resolverName, TryLendV2Req tryLendV2Req) {
    }

    @Override
    public void postProcess(String resolverName, TryLendV2Req tryLendV2Req, TryLendV2Resp tryLendV2Resp) {
    }
}
