package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.def.Organization;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.OrganizationSurface;
import cn.sunline.cls.param.surface.api.protocol.item.OrganizationItem;
import cn.sunline.common.enums.Indicator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;



/**
 * <p>
 * 参数 Surface 实现类
 * </p>
 *
 * @version 1.0 2019-05-14 修改内容:初版
 */
@Service
public class OrganizationSurfaceImpl implements OrganizationSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private ParameterFacility facility;

	@Override
	public OrganizationItem getOrg() throws Exception {
		   Organization org = facility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY, Organization.class);
		    if (null == org)
		        org = new Organization();
		    
		    OrganizationItem item = this.conversionToPage(org);
			return item;
	}

	@Override
	public void organizationEdit(OrganizationItem item) throws Exception {
		logger.debug("更新Organization");
		Organization preOrg = facility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY, Organization.class);
		if (preOrg == null) {
			preOrg = new Organization();
			preOrg = this.setValues(preOrg, item);
			facility.addNewParameter(ParameterFacility.GLOBAL_KEY, preOrg.organizationName, preOrg);
		} else {
			preOrg = this.setValues(preOrg, item);
			facility.updateParameterObject(ParameterFacility.GLOBAL_KEY, preOrg.organizationName, preOrg);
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
