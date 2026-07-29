package cn.sunline.cls.param.surface.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import cn.sunline.cls.param.surface.ChannelSurface;
import cn.sunline.cls.param.surface.api.protocol.item.AccountItem;
import cn.sunline.cls.param.surface.api.protocol.item.AgentPartnerItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.cls.param.def.Account;
import cn.sunline.cls.param.def.AgentPartner;
import cn.sunline.cls.param.service.ParameterFacility;

/**
 * 资金合作方服务
 */
@Service
@Transactional
public class ChannelSurfaceImpl implements ChannelSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility facility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	/**
	 * 查询列表
	 */
	@Override
	public FetchResponse<?> queryChannelList(FetchRequest request) {
		List<AgentPartner> list = new ArrayList<>();
		list = facility.retrieveParameterObjectList(AgentPartner.class);
		List<AgentPartnerItem> items = new ArrayList<AgentPartnerItem>();
		if (null != list && list.size() > 0) {
		    for (AgentPartner ap : list) {
		        if (StringUtils.isNotBlank(request.getParameter("agentPartnerCd")) && !ap.agentPartnerCd.contains(request.getParameter("agentPartnerCd").trim()))
		            continue;
		        items.add(this.conversionToPage(ap));
		    }
		}
		FetchResponse<AgentPartnerItem> fetch = new FetchResponse<>();
		fetch.setRows(items);
		fetch.setTotal(items.size());
		return fetch;
	}
	@Override
	public AgentPartner queryByChannelCd(String agentPartnerCd) {
		return facility.retrieveParameterObject(agentPartnerCd, AgentPartner.class);

	}
	@Override
	public void addChannel(AgentPartnerItem item) {
		AgentPartner cm = new AgentPartner();
		this.SetValues(cm, item, true);
		facility.addNewParameter(item.getAgentPartnerCd(), cm.agentPartnerName, cm);
		
	}
	@Override
	public void edit(AgentPartnerItem agentPartner) {
		AgentPartner cm = facility.retrieveParameterObject(agentPartner.getAgentPartnerCd(),
				AgentPartner.class);
		this.SetValues(cm, agentPartner, false);
		facility.updateParameterObject(agentPartner.getAgentPartnerCd(), cm.agentPartnerName, cm);
	}
	@Override
	public void del(List<String> agentPartnerCds) {
		if (agentPartnerCds != null && agentPartnerCds.size() > 0) {
			for (String key : agentPartnerCds) {
				logger.debug("删除渠道参数:[{}]", key);
				facility.deleteParameterObject(key, AgentPartner.class);
			}
		}
	}
	@Override
	public AgentPartnerItem queryAgentPartnerItemForEdit(String agentPartnerCd) {
		AgentPartner cm = queryByChannelCd(agentPartnerCd);
		return this.conversionToPage(cm);
	}
	
	/**
	 * jsp页面值转化
	 * 
	 * @param ap
	 * @param api
	 * @param isAdd
	 *            区分新增或者修改
	 * @return
	 */
	private AgentPartner SetValues(AgentPartner ap, AgentPartnerItem api, Boolean isAdd) {
		if (isAdd) {
			ap.agentPartnerCd = api.getAgentPartnerCd();
		}
		ap.agentPartnerName = api.getAgentPartnerName();
		ap.orgCode = api.getOrgCode();
		ap.orgType = api.getOrgType();
		ap.province = api.getProvince();
		ap.city = api.getCity();
		ap.district = api.getDistrict();
		ap.cooperateState = api.getCooperateState();
		ap.address = api.getAddress();
		ap.legalRepresent = api.getLegalRepresent();
		ap.periodOfValidity = api.getPeriodOfValidity();
		ap.email = api.getEmail();
		ap.fax = api.getFax();
		ap.contactPerson = api.getContactPerson();
		ap.contactPersonPhone = api.getContactPersonPhone();
		// 对公账户
		Account corpAcct = new Account();
		corpAcct.acctType = api.getCorpAcctType();
		corpAcct.acctNo = api.getCorpAcctNo();
		corpAcct.acctName = api.getCorpAcctName();
		corpAcct.bankCode = api.getCorpBankCode();
		corpAcct.bankName = api.getCorpBankName();
		corpAcct.unionBankNo = api.getCorpUnionBankNo();
		corpAcct.reservedPhone = api.getCorpReservedPhone();
		ap.corpAcct = corpAcct;
		// 理赔账户
		Account claimsAcct = new Account();
		claimsAcct.acctType = api.getClaimsAcctType();
		claimsAcct.acctNo = api.getClaimsAcctNo();
		claimsAcct.acctName = api.getClaimsAcctName();
		claimsAcct.bankCode = api.getClaimsBankCode();
		claimsAcct.bankName = api.getClaimsBankName();
		claimsAcct.unionBankNo = api.getClaimsUnionBankNo();
		claimsAcct.reservedPhone = api.getClaimsReservedPhone();
		ap.claimsAcct = claimsAcct;
		return ap;
	}
	
	/** 
	 * <p>转换为item</p>
	 * <p>date：2017年7月18日上午11:34:02</p>
	 * @author Zcoup
	 * @param ap
	 * @return
	 */
	private AgentPartnerItem conversionToPage(AgentPartner ap) {
	    AgentPartnerItem api = new AgentPartnerItem();
        api.setAgentPartnerCd(ap.agentPartnerCd);
        api.setAgentPartnerName(ap.agentPartnerName);
        api.setOrgCode(ap.orgCode);
        api.setOrgType(ap.orgType);
        api.setProvince(ap.province);
        api.setCity(ap.city);
        api.setDistrict(ap.district);
        api.setCooperateState(ap.cooperateState);
        api.setAddress(ap.address);
        api.setLegalRepresent(ap.legalRepresent);
        api.setPeriodOfValidity(ap.periodOfValidity);
        api.setEmail(ap.email);
        api.setFax(ap.fax);
        api.setContactPerson(ap.contactPerson);
        api.setContactPersonPhone(ap.contactPersonPhone);
        
        api.setCorpAcctType(ap.corpAcct.acctType);
        api.setCorpAcctNo(ap.corpAcct.acctNo);
        api.setCorpAcctName(ap.corpAcct.acctName);
        api.setCorpBankCode(ap.corpAcct.bankCode);
        api.setCorpBankName(ap.corpAcct.bankName);
        api.setCorpUnionBankNo(ap.corpAcct.unionBankNo);
        api.setCorpReservedPhone(ap.corpAcct.reservedPhone);
        
        api.setClaimsAcctType(ap.claimsAcct.acctType);
        api.setClaimsAcctNo(ap.claimsAcct.acctNo);
        api.setClaimsAcctName(ap.claimsAcct.acctName);
        api.setClaimsBankCode(ap.claimsAcct.bankCode);
        api.setClaimsBankName(ap.claimsAcct.bankName);
        api.setClaimsUnionBankNo(ap.claimsAcct.unionBankNo);
        api.setClaimsReservedPhone(ap.claimsAcct.reservedPhone);
        
        // 对公账户
        api.setCorpAcct(this.conversionAccountToPage(ap.corpAcct));
        // 理赔账户
        api.setClaimsAcct(this.conversionAccountToPage(ap.claimsAcct));
	    return api;
	}

	@Override
	public Map<String, String> getSelectFundPartnerData() {
		Map<String, String> res = new HashMap<String, String>();
		List<AgentPartner> list = facility.retrieveParameterObjectList(AgentPartner.class);
		if (list != null && list.size() > 0) {
			for (AgentPartner cm : list) {
				res.put(cm.agentPartnerCd, cm.agentPartnerName);
			}
		}
		return res;
	}
	/** 
	 * <p>将账户信息转换为item对象</p>
	 * <p>date：2017年7月18日下午4:30:01</p>
	 * @author Zcoup
	 * @param account
	 * @return
	 */
	private AccountItem conversionAccountToPage(Account account) {
        AccountItem item = new AccountItem();
        item.setAcctType(account.acctType);
        item.setAcctNo(account.acctNo);
        item.setAcctName(account.acctName);
        item.setBankCode(account.bankCode);
        item.setBankName(account.bankName);
        item.setUnionBankNo(account.unionBankNo);
        item.setReservedPhone(account.reservedPhone);
        return item;
    }
	@Override
	public Map<String, String> getSelectAgentPartnerData() {
		Map<String, String> res = new HashMap<String, String>();
		List<AgentPartner> list = facility.retrieveParameterObjectList(AgentPartner.class);
		if (list != null && list.size() > 0) {
			for (AgentPartner cm : list) {
				res.put(cm.agentPartnerCd, cm.agentPartnerName);
			}
		}
		return res;
	}
	
}
