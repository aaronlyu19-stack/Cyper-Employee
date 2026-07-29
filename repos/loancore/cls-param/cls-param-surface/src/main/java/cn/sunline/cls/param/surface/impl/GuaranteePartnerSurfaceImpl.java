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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.cls.param.def.Account;
import cn.sunline.cls.param.def.FundPartner;
import cn.sunline.cls.param.def.GuaranteePartner;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.GuaranteePartnerSurface;
import cn.sunline.cls.param.surface.api.protocol.item.AccountItem;
import cn.sunline.cls.param.surface.api.protocol.item.GuaranteePartnerItem;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * 资金合作方服务
 */
@Service
@Transactional
public class GuaranteePartnerSurfaceImpl implements GuaranteePartnerSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility facility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Override
	public FetchResponse queryGuaranteePartnerList(FetchRequest request) {
		List<GuaranteePartner> partnerList = facility.retrieveParameterObjectList(GuaranteePartner.class);
		List<GuaranteePartnerItem> items = new ArrayList<GuaranteePartnerItem>();
		if (null != partnerList && partnerList.size() > 0) {
		    for (GuaranteePartner partner : partnerList) {
		        if (StringUtils.isNotBlank(request.getParameter("guarPartnerCd")) && !partner.guarPartnerCd.contains(request.getParameter("guarPartnerCd").trim()))
		            continue;
		        if (StringUtils.isNotBlank(request.getParameter("guarPartnerName")) && !partner.guarPartnerName.contains(request.getParameter("guarPartnerName").trim()))
		            continue;
		        GuaranteePartnerItem item = this.conversionToPage(partner);
		        items.add(item);
		    }
		}
        FetchResponse fetch = new FetchResponse<>();
        fetch.setRows(items);
        fetch.setTotal(items.size());
        return fetch;
	}
	
	@Override
	public GuaranteePartnerItem queryByGuaranteePartnerEdit(String guarPartnerCd) {
		GuaranteePartner guaranteePartner = facility.retrieveParameterObject(guarPartnerCd, GuaranteePartner.class);
	    if (null == guaranteePartner) {
	    logger.debug("查询：找不到保障服务方，guarPartnerCd={}", guarPartnerCd);
	       throw new ProcessException("查询：找不到保障服务方，guarPartnerCd=" + guarPartnerCd);
	    }
	    GuaranteePartnerItem item = this.conversionToPage(guaranteePartner);
	    return item;
	}
	
	/**
	 * 根据保障服务方合作方代码查询
	 */
	@Override
	public GuaranteePartner queryByGuaranteePartnerCd(String guarPartnerCd) {
		return facility.retrieveParameterObject(guarPartnerCd, GuaranteePartner.class);
	}
	
	@Override
	public void addByGuaranteePartner(GuaranteePartnerItem item) {
		GuaranteePartner guaranteePartner = this.conversionToDb(item);
        facility.addNewParameter(guaranteePartner.guarPartnerCd, guaranteePartner.guarPartnerName, guaranteePartner);
		
	}
	
	@Override
	public void edit(GuaranteePartnerItem  item) {
		GuaranteePartner guaranteePartner = facility.retrieveParameterObject(item.getGuarPartnerCd(), GuaranteePartner.class);
        if (null == guaranteePartner) {
            logger.debug("查询：找不到保障服务方，guarPartnerCd={}", item.getGuarPartnerCd());
            throw new ProcessException("查询：找不到保障服务方，guarPartnerCd=" + item.getGuarPartnerCd());
        }
        guaranteePartner = this.conversionToDb(item);
        facility.updateParameterObject(guaranteePartner.guarPartnerCd, guaranteePartner.guarPartnerName, guaranteePartner);
		
	}
	
	@Override
	public void del(String[] guarPartnerCds) {
		 if (null != guarPartnerCds && guarPartnerCds.length > 0) {
	            for (String code : guarPartnerCds) {
	                facility.deleteParameterObject(code, GuaranteePartner.class);
	            }
	        } else {
	            logger.debug("删除出错：没有传入保障服务方数据");
	            throw new ProcessException("删除出错：没有传入保障服务方数据");
	        }
	}
	
	/** 
     * <p>私有方法：转换成保障服务方item对象</p>
     * <p>date：2017年6月12日下午2:46:06</p>
     * @author Zcoup
     * @param guaranteePartner
     * @return
     */
    private GuaranteePartnerItem conversionToPage(GuaranteePartner guaranteePartner) {
        GuaranteePartnerItem item = new GuaranteePartnerItem();
        // 基本信息
        item.setGuarPartnerCd(guaranteePartner.guarPartnerCd);
        item.setGuarPartnerName(guaranteePartner.guarPartnerName);
        item.setOrgCode(guaranteePartner.orgCode);
        item.setOrgType(guaranteePartner.orgType);
        item.setCooperateState(guaranteePartner.cooperateState);
        item.setProvince(guaranteePartner.province);
        item.setCity(guaranteePartner.city);
        item.setDistrict(guaranteePartner.district);
        item.setAddress(guaranteePartner.address);
        item.setLegalRepresent(guaranteePartner.legalRepresent);
        item.setPeriodOfValidity(guaranteePartner.periodOfValidity);
        item.setEmail(guaranteePartner.email);
        item.setContactPerson(guaranteePartner.contactPerson);
        item.setContactPersonPhone(guaranteePartner.contactPersonPhone);
        item.setFax(guaranteePartner.fax);
        
        item.setCorpAcctType(guaranteePartner.corpAccount.acctType);
        item.setCorpAcctNo(guaranteePartner.corpAccount.acctNo);
        item.setCorpAcctName(guaranteePartner.corpAccount.acctName);
        item.setCorpBankCode(guaranteePartner.corpAccount.bankCode);
        item.setCorpBankName(guaranteePartner.corpAccount.bankName);
        item.setCorpUnionBankNo(guaranteePartner.corpAccount.unionBankNo);
        item.setCorpReservedPhone(guaranteePartner.corpAccount.reservedPhone);
        
        item.setClaimsAcctType(guaranteePartner.claimsAccount.acctType);
        item.setClaimsAcctNo(guaranteePartner.claimsAccount.acctNo);
        item.setClaimsAcctName(guaranteePartner.claimsAccount.acctName);
        item.setClaimsBankCode(guaranteePartner.claimsAccount.bankCode);
        item.setClaimsBankName(guaranteePartner.claimsAccount.bankName);
        item.setClaimsUnionBankNo(guaranteePartner.claimsAccount.unionBankNo);
        item.setClaimsReservedPhone(guaranteePartner.claimsAccount.reservedPhone);
        
        // 对公账户
        item.setCorpAccount(this.conversionAccountToPage(guaranteePartner.corpAccount));
        // 理赔账户
        item.setClaimsAccount(this.conversionAccountToPage(guaranteePartner.claimsAccount));
        return item;
    }
    
    /** 
     * <p>私有方法：转换成保障服务方数据库定义对象</p>
     * <p>date：2017年6月12日下午3:03:48</p>
     * @author Zcoup
     * @param item
     * @return
     */
    private GuaranteePartner conversionToDb(GuaranteePartnerItem item) {
        GuaranteePartner guaranteePartner = new GuaranteePartner();
        // 基本信息
        guaranteePartner.guarPartnerCd = item.getGuarPartnerCd();
        guaranteePartner.guarPartnerName = item.getGuarPartnerName();
        guaranteePartner.orgCode = item.getOrgCode();
        guaranteePartner.orgType = item.getOrgType();
        guaranteePartner.cooperateState = item.getCooperateState();
        guaranteePartner.province = item.getProvince();
        guaranteePartner.city = item.getCity();
        guaranteePartner.district = item.getDistrict();
        guaranteePartner.address = item.getAddress();
        guaranteePartner.legalRepresent = item.getLegalRepresent();
        guaranteePartner.periodOfValidity = item.getPeriodOfValidity();
        guaranteePartner.email = item.getEmail();
        guaranteePartner.contactPerson = item.getContactPerson();
        guaranteePartner.contactPersonPhone = item.getContactPersonPhone();
        guaranteePartner.fax = item.getFax();
        // 对公账户
        guaranteePartner.corpAccount = this.conversionAccountToDb(item, "corp");
        // 理赔账户
        guaranteePartner.claimsAccount = this.conversionAccountToDb(item, "claims");
        return guaranteePartner;
    }
    /** 
     * <p>转换账户为item对象</p>
     * <p>date：2017年6月12日下午3:16:25</p>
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
    
    /** 
     * <p>转换账户为数据库定义对象</p>
     * <p>date：2017年6月12日下午3:16:55</p>
     * @author Zcoup
     * @param item
     * @return
     */
    private Account conversionAccountToDb(GuaranteePartnerItem item, String type) {
        Account account = new Account();
        if (type.equals("corp")) {
            account.acctType = item.getCorpAcctType();
            account.acctNo = item.getCorpAcctNo();
            account.acctName = item.getCorpAcctName();
            account.bankCode = item.getCorpBankCode();
            account.bankName = item.getCorpBankName();
            account.unionBankNo = item.getCorpUnionBankNo();
            account.reservedPhone = item.getCorpReservedPhone();
        } else if (type.equals("claims")) {
            account.acctType = item.getClaimsAcctType();
            account.acctNo = item.getClaimsAcctNo();
            account.acctName = item.getClaimsAcctName();
            account.bankCode = item.getClaimsBankCode();
            account.bankName = item.getClaimsBankName();
            account.unionBankNo = item.getClaimsUnionBankNo();
            account.reservedPhone = item.getClaimsReservedPhone();
        } else {
            return null;
        }
        return account;
    }

    @Override
    public Map<String, String> getGuarPartnerCodeNameMap() {
        Map<String, String> map = new HashMap<String, String>();
        List<GuaranteePartner> list = facility.retrieveParameterObjectList(GuaranteePartner.class);
        if (null != list) {
            for (GuaranteePartner gua : list) {
                map.put(gua.guarPartnerCd, gua.guarPartnerName);
            }
        }
        return map;
    }
    
}
