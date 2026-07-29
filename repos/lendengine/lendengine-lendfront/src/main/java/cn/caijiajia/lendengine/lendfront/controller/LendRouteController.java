package cn.caijiajia.lendengine.lendfront.controller;

import cn.caijiajia.lendengine.common.req.LendRouteV2Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.LendRouteServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import static cn.caijiajia.lendengine.lendfront.util.LFRespUtil.respFail;

@RestController
@RequestMapping("/lendV2")
@Slf4j
public class LendRouteController {

	@Autowired
	private LendRouteServiceImpl lendRouteService;

	/**
	 * 借款2.0路由
	 */
	@GetMapping(value = "/lendRoute")
	public LendRouteV2Resp lendRouteV2(@Valid LendRouteV2Req lendRouteV2Req) {
		try {
			//启动工作流
			return lendRouteService.lendRoute(lendRouteV2Req);
		} catch (Exception e) {
			return respFail(e, LendRouteV2Resp.class);
		}
	}



}
