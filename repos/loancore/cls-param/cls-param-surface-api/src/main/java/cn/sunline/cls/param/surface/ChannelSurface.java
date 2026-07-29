package cn.sunline.cls.param.surface;

import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.AgentPartner;
import cn.sunline.cls.param.surface.api.protocol.item.AgentPartnerItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 资金合作方
 * </p>
 */
public interface ChannelSurface {

/*
	*//**
	 * 查询渠道协作方列表分页数据
	 * 
	 * @param fundPartner
	 * @param pageInfo
	 * @return
	 */
	FetchResponse<?> queryChannelList(FetchRequest request);
	/**
	 * 根据渠道协作方代码查询
	 * @param fundPartnerCd
	 * @return
	 */
	AgentPartner queryByChannelCd(String agentPartnerCd);
	/**
	 * 新增渠道协作方保存
	 * @param fundPartner
	 */
	void addChannel(AgentPartnerItem item);
	/**
	 * 修改渠道协作方
	 * @param fundPartner
	 */
	void edit(AgentPartnerItem agentPartner);

	/**
	 * 根据渠道协作方代码批量删除记录
	 * @param mulctTableCds
	 */
	void del(List<String> agentPartnerCds);
	/**
	 * 查询所有的渠道协作方数据，生成map集合
	 * @return
	 */
	Map<String, String> getSelectFundPartnerData();
	/**
	 * 根据渠道协作方代码查询,初始化修改数据
	 * @param fundPartnerCd
	 * @return
	 */
	AgentPartnerItem queryAgentPartnerItemForEdit(String agentPartnerCd);
	/***
	 * 查询所有的渠道管理数据，生成map集合
	 * @return
	 */
	Map<String, String> getSelectAgentPartnerData();
	
}
