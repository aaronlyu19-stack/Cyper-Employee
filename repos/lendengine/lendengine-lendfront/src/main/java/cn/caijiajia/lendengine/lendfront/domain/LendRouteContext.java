package cn.caijiajia.lendengine.lendfront.domain;


import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LendRouteContext extends LendContext {

	/**
	 * 入参请求
	 */
	private LendRouteV2Bo lendRouteV2Bo;


	/**
	 * 返回参数
	 */
	private LendRouteV2Resp lendRouteResp;


	/**
	 * 目前节点信息
	 */
	private ProcessNode processNode;


	/**
	 * 资金配置信息
	 */
	private FundInfo fundInfo;


	/**
	 * 营销客群策略
	 */
	private CustomerStrategy customerStrategy;

	/**
	 * 精确范围
	 */
	private boolean narrowFlag;


}
