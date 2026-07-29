package cn.sunline.loancoreopr.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.frontInterfase.LockCodeInterfase;
import cn.sunline.cls.base.surface.loanManage.ClsLoanSurface;
import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.feignReq.LockCodeReq;
import cn.sunline.feignReq.LockCodeResultResp;

@RestController
public class LockCodContoller {
	private Logger logger = LoggerFactory.getLogger(LockCodContoller.class);
	@Autowired
	private LockCodeInterfase lockCodeInterfase;

	@Autowired
	private ClsLoanSurface clsLoanSurface;

	/**
	 * 查询分期
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/termQuery", produces = "application/json;charset=UTF-8")
	public LockCodeResultResp termQueryGroup(@RequestBody LockCodeReq req) {
		return lockCodeInterfase.termQueryGroup(req);
	}

	/**
	 * 分期停息停费
	 * @param req.termId
	 * @return
	 */
	@PostMapping(value = "/updateTermDealType")
	public LockCodeResultResp updateTermDealType(@RequestBody LockCodeReq req) {
		return lockCodeInterfase.editTermGroup(req);
	}

	/**
	 * 查询借据列表
	 * @param req
	 * @return
	 * @throws Exception
	 */
	@PostMapping(value = "/lockCodeOperation/list")
	public FetchResponse tnmAssetTaggingGroup(@RequestBody LockCodeReq req) throws Exception {
		FetchResponse resp = new FetchResponse<>();
		List<LockCodeResultResp> list = lockCodeInterfase.listQueryGroup(req);
		resp.setRows(list);
		return resp;
	}

	/**
	 * 查询除C,0-9的锁定码
	 * @return
	 * @throws Exception
	 */
	@GetMapping(value = "/lockCodeParamData")
	public FetchResponse lockCodeParamData() throws Exception {
		Map<String, BlockCode> map = clsLoanSurface.queryCodeExcludeC();
		FetchResponse resp = new FetchResponse<>();
		List<BlockCode> list = new ArrayList<>();
		for (String code : map.keySet()) {
			list.add(map.get(code));
		}
		resp.setRows(list);
		return resp;
	}
	@PostMapping(value = "/commitEditOperation")
	public LockCodeResultResp editLockCodeGroup(@RequestBody LockCodeReq req){
		LockCodeResultResp resp =lockCodeInterfase.editLockCodeGroup(req);
		return resp;
	}
}
