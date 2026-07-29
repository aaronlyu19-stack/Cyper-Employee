package cn.sunline.cls.param.surface.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.param.surface.IOrgSurface;
import cn.sunline.cls.param.surface.api.protocol.item.OrganizationItem;
import cn.sunline.cls.param.def.Organization;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.enums.Indicator;

/**
 * 机构接口实现类
 * 
 * @author chenpengyu 13526652680 2017年3月1日 上午10:22:09
 */
@Service
@Transactional
public class OrgSurface implements IOrgSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility parameterFacility;

	@Override
	public OrganizationItem getOrg() {
	    Organization org = parameterFacility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY, Organization.class);
	    if (null == org)
	        org = new Organization();
	    
	    OrganizationItem item = this.conversionToPage(org);
		return item;
	}

	@Override
	public void edit(OrganizationItem item) {
		logger.debug("更新Organization");
		Organization preOrg = parameterFacility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY, Organization.class);
		if (preOrg == null) {
			preOrg = new Organization();
			preOrg = this.setValues(preOrg, item);
			parameterFacility.addNewParameter(ParameterFacility.GLOBAL_KEY, preOrg.organizationName, preOrg);
		} else {
			preOrg = this.setValues(preOrg, item);
			parameterFacility.updateParameterObject(ParameterFacility.GLOBAL_KEY, preOrg.organizationName, preOrg);
		}
	}
	
	private Organization setValues(Organization org, OrganizationItem item) {
		org.organizationName = item.getOrganizationName() == null ? null : item.getOrganizationName();
		org.description = item.getDescription() == null ? null : item.getDescription();
		org.hotLine = item.getHotLine() == null ? null : item.getHotLine();
		org.address = item.getAddress() == null ? null : item.getAddress();
		org.baseCurrency = item.getBaseCurrency() == null ? null : item.getBaseCurrency();
		org.bankAcctName = item.getBankAcctName() == null ? null : item.getBankAcctName();
		org.bankAcctNo = item.getBankAcctNo() == null ? null : item.getBankAcctNo();
		org.bankName = item.getBankName() == null ? null : item.getBankName();
		org.bankCode = item.getBankCode() == null ? null : item.getBankCode();
		org.isCollectFullDate = item.getIsCollectFullDate() == null ? null : Indicator.valueOf(item.getIsCollectFullDate());
		org.glLevel = item.getGlLevel() == null ? null : item.getGlLevel();
		return org;
	}
	
	private OrganizationItem conversionToPage(Organization org) {
	    OrganizationItem item =  new OrganizationItem();
	    item.setAddress(org.address);
	    item.setBankAcctName(org.bankAcctName);
	    item.setBankAcctNo(org.bankAcctNo);
	    item.setBankCode(org.bankCode);
	    item.setBankName(org.bankName);
	    item.setBaseCurrency(org.baseCurrency);
	    item.setDescription(org.description);
	    item.setGlLevel(org.glLevel);
	    item.setHotLine(org.hotLine);
	    item.setIsCollectFullDate(org.isCollectFullDate + "");
	    item.setOrganizationName(org.organizationName);
	    return item;
	}

}
