package cn.caijiajia.lendengine.common.bo;


import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import lombok.*;
import org.apache.commons.lang3.time.StopWatch;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Future;


@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LendRouteContextV3 {
	@FlowNodeBizData(type = ContextBizDataType.PROXY)
	private LendRouteV3Bo lendRouteBoV3 = new LendRouteV3Bo();
	private FundInfoV3 fundInfoV3 = new FundInfoV3();
	private LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
	private CustomerStrategyBoV3 customerStrategyV3Bo = new CustomerStrategyBoV3();
	private String process;
	private LinkedHashMap<String,String> invokeSeq = new LinkedHashMap<>();

	/**
	 * 借款路由缓存信息
	 */
	private LendRouteCacheBo lendRouteCacheBo;

	/**
	 * 借款超出范围信息
	 */
	private LendOutOfRangeBo lendOutOfRangeBo;

	/**
	 * 实时额度
	 */
	private Future<List<GetLimitResp>> limitResult;

	/**
	 * 业务耗时：ms
	 */
	private long bizDuration;

	private String lendRouteBizSerial;

	public LendRouteCacheBo fetchLendRouteCacheBo() {
		if (lendRouteCacheBo == null) {
			lendRouteCacheBo = new LendRouteCacheBo();
		}
		return lendRouteCacheBo;
	}

	public void buildBizDuration(StopWatch started) {
		started.stop();
		this.bizDuration = started.getTime();
	}

}
