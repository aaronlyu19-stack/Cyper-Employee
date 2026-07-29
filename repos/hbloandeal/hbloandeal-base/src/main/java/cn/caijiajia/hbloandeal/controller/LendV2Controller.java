package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.AopSlice;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.aspect.SliceType;
import cn.caijiajia.hbloandeal.bo.lendv2.LendCacheInfo;
import cn.caijiajia.hbloandeal.lend.req.LendExitReq;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.exit.LendExitManage;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * LendV2Controller - 借款2.0
 *
 * @author: huang_jiangling
 * @date: 2019/11/12
 **/
@RestController
@RequestMapping("/lend/v2")
public class LendV2Controller {

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendExitManage lendExitManage;


    @GetMapping(value = "/cache")
    public LendCacheInfo cache(@RequestParam String loanLifeToken) {
        return lendV2CacheService.obtainCacheDataNullable(loanLifeToken);
    }

    @ApiOperation("借款退出")
    @PostMapping(value = "/exit")
    @AopSlice(sliceType = {SliceType.INTERVAL})
    @VerifySession
    public void exit(@RequestBody LendExitReq req) {
        req.setUid(ParameterThreadLocal.getUid());
        lendExitManage.resolveLendProcess(req);
    }
}
