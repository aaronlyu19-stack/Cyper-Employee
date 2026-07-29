package cn.caijiajia.lendfacade.feignclient;

import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.req.LendRouteRequest;
import cn.caijiajia.lendfacade.common.req.LendSubmitRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import cn.caijiajia.lendfacade.common.resp.LendSubmitResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "lendengine", path = "/lendengine/lendfacade")
public interface LendFacadeFeignClient {

    /**
     * 借款撮合
     *
     * @param lendMatchRequest
     * @return
     */
    @PostMapping("/lend_match")
    LendMatchResponse lendMatch(@Valid @RequestBody LendMatchRequest lendMatchRequest);

    /**
     * 借款路由
     *
     * @param request
     * @return
     */
    @PostMapping("/lend_route")
    LendRouteResponse lendRoute(@Valid @RequestBody LendRouteRequest request);

    /**
     * 借款提交
     *
     * @param request
     * @return
     */
    @PostMapping("/lend_submit")
    LendSubmitResponse submitLend(@Valid @RequestBody LendSubmitRequest request);

    /**
     * 借款确认
     *
     * @param request
     * @return
     */
    @PostMapping("/lend_confirm")
    LendConfirmResponse confirmLend(@Valid @RequestBody LendConfirmRequest request);


}
