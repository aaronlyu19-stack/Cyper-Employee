package cn.caijiajia.hbloandeal.service.lendv3.tryLend;

import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolverContainer;
import cn.caijiajia.hbloandeal.service.lendv2.component.TryLendResolverLogInterceptor;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.MaintainenceLendResolver;
import cn.caijiajia.hbloandeal.service.lendv3.LendV1Resolver;
import cn.caijiajia.hbloandeal.service.lendv3.LendV3Resolver;
import com.google.common.collect.ImmutableList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TryLendV3Service {


    @Autowired
    private MaintainenceLendResolver maintainenceLendResolver;

    @Resource(name = "lendV1Resolver")
    private LendV1Resolver lendV1Resolver;

    @Resource(name = "lendV3Resolver")
    private LendV3Resolver lendV3Resolver;


    public TryLendV2Resp tryLend(TryLendV2Req req) {
        return new LendResolverContainer<TryLendV2Req, TryLendV2Resp>()
                .ofLendResolver(
                        ImmutableList.of(
                                maintainenceLendResolver,
                                lendV3Resolver,
                                lendV1Resolver
                        )
                ).ofInterceptor(
                        ImmutableList.of(new TryLendResolverLogInterceptor())
                )
                .resolveLendProcess(req);
    }
}
