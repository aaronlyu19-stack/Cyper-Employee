package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.def.Account;
import cn.sunline.cls.param.def.FundPartner;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IFundPartnerSurface;
import cn.sunline.cls.param.surface.api.protocol.item.FundPartnerItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资金合作方服务
 */
@Service
@Transactional
public class FundPartnerSurfaceImpl implements IFundPartnerSurface {


	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility facility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	/**
	 * 查询资金合作方列表分页数据
	 */
	@Override
	public FetchResponse<?> queryFundPartnerList(FetchRequest request) {
		logger.debug("查询资金合作方数据");
		List<FundPartner> fundPartnerList = new ArrayList<FundPartner>();
		List<FundPartnerItem> items = new ArrayList<FundPartnerItem>();
		fundPartnerList = facility.retrieveParameterObjectList(FundPartner.class);
		if (null != fundPartnerList && fundPartnerList.size() > 0) {
		    for (FundPartner fp : fundPartnerList) {
		        if (StringUtils.isNotBlank(request.getParameter("fundPartnerCd")) && !fp.fundPartnerCd.contains(request.getParameter("fundPartnerCd").trim()))
		            continue;
		        if (StringUtils.isNotBlank(request.getParameter("fundPartnerName")) && !fp.fundPartnerName.contains(request.getParameter("fundPartnerName").trim()))
		            continue;
		        FundPartnerItem item = new FundPartnerItem();
		        this.getItemFromEntity(fp.fundPartnerCd, fp, item);
		        items.add(item);
		    }
		}
		int startRow = (request.getPage()-1)*request.getPageSize();
		int endRow = startRow + request.getPageSize() ;
		endRow = endRow > items.size() ? items.size() : endRow;
		FetchResponse<FundPartnerItem> fetchFundPartner=new FetchResponse<>();
		fetchFundPartner.setRows(items);
		fetchFundPartner.setTotal(items.size());
		return fetchFundPartner;
	}


	/**
	 * 根据资金合作方代码查询
	 */
	@Override
	public FundPartner queryByFundPartnerCd(String fundPartnerCd) {
		return facility.retrieveParameterObject(fundPartnerCd, FundPartner.class);
	}

	/**
	 * 根据资金合作方代码查询,初始化修改数据
	 * 
	 * @param fundPartnerCd
	 * @return FundPartnerItem
	 */
	@Override
	public FundPartnerItem queryFundPartnerItemForEdit(String fundPartnerCd) {
		FundPartner fp = queryByFundPartnerCd(fundPartnerCd);
		FundPartnerItem fpI = new FundPartnerItem();
		getItemFromEntity(fundPartnerCd, fp, fpI);
		return fpI;
	}
	/**
	 * 新增资金合作方
	 */
	@Override
	public void addFundPartner(FundPartnerItem param) {
		logger.debug("新增资金合作方参数:[{}]", param.getFundPartnerCd());
		FundPartner fp = new FundPartner();
		this.SetValues(fp, param, true);
		facility.addNewParameter(param.getFundPartnerCd(), param.getFundPartnerName(), fp);
		
	}

	/**
	 * 修改资金合作方
	 */
	@Override
	public void edit(FundPartnerItem fundPartner) {
		logger.debug("修改资金合作方参数:[{}]", fundPartner.getFundPartnerCd());
		FundPartner fp = facility.retrieveParameterObject(fundPartner.getFundPartnerCd(), FundPartner.class);
		this.SetValues(fp, fundPartner, false);
		facility.updateParameterObject(fundPartner.getFundPartnerCd(), fundPartner.getFundPartnerName(), fp);

	}

	/**
	 * 根据资金合作方代码批量删除记录
	 */
	@Override
	public void del(List<String> fundPartnerCds) {
		if (fundPartnerCds != null && fundPartnerCds.size() > 0) {
			for (String key : fundPartnerCds) {
				logger.debug("删除资金合作方参数:[{}]", key);
				facility.deleteParameterObject(key, FundPartner.class);
			}
		}

	}

	/**
	 * 查询所有的资金合作方数据，生成map集合
	 */
	@Override
	public Map<String, String> getSelectFundPartnerData() {
		Map<String, String> res = new HashMap<String, String>();
		List<FundPartner> list = facility.retrieveParameterObjectList(FundPartner.class);
		if (list != null && list.size() > 0) {
			for (FundPartner fp : list) {
				res.put(fp.fundPartnerCd, fp.fundPartnerName);
			}
		}
		return res;
	}

	/**
	 * jsp页面值转化
	 * 
	 * @param fp
	 * @param fpI
	 * @param isAdd
	 *            区分新增或者修改
	 * @return
	 */
	private FundPartner SetValues(FundPartner fp, FundPartnerItem fpI, Boolean isAdd) {
		if (isAdd) {
			fp.fundPartnerCd = fpI.getFundPartnerCd();
		}

		fp.fundPartnerName = fpI.getFundPartnerName();
		fp.orgCode = fpI.getOrgCode();
		fp.orgType = fpI.getOrgType();
		fp.province = fpI.getProvince();
		fp.city = fpI.getCity();
		fp.district = fpI.getDistrict();
		fp.cooperateState = fpI.getCooperateState();
		fp.address = fpI.getAddress();
		fp.legalRepresent = fpI.getLegalRepresent();
		fp.periodOfValidity = fpI.getPeriodOfValidity();
		fp.contactPerson = fpI.getContactPerson();
		fp.contactPersonPhone = fpI.getContactPersonPhone();
		fp.email = fpI.getEmail();
		fp.fax = fpI.getFax();

		// 账户信息
		Account corpAcct = new Account();
		corpAcct.acctNo = fpI.getAcctNo();
		corpAcct.acctType = fpI.getAccountType();
		corpAcct.bankProvince = fpI.getBankProvince();
		corpAcct.bankCity = fpI.getBankCity();
		corpAcct.bankDistrict = fpI.getBankDistrict();
		corpAcct.bankCode = fpI.getBankCode();
		corpAcct.bankName = fpI.getBankName();
		corpAcct.unionBankNo = fpI.getUnionBankNo();
		fp.corpAcct = corpAcct;
		return fp;
	}
	private void getItemFromEntity(String fundPartnerCd, FundPartner fp, FundPartnerItem fpI) {
		fpI.setFundPartnerCd(fundPartnerCd);
		fpI.setFundPartnerName(fp.fundPartnerName);
		fpI.setOrgCode(fp.orgCode);
		fpI.setOrgType(fp.orgType);
		fpI.setProvince(fp.province);
		fpI.setCity(fp.city);
		fpI.setDistrict(fp.district);
		fpI.setCooperateState(fp.cooperateState);
		fpI.setAddress(fp.address);
		fpI.setContactPerson(fp.contactPerson);
		fpI.setContactPersonPhone(fp.contactPersonPhone);
		fpI.setLegalRepresent(fp.legalRepresent);
		fpI.setPeriodOfValidity(fp.periodOfValidity);
		fpI.setEmail(fp.email);
		fpI.setFax(fp.fax);

		/// 账户信息
		fpI.setAccountType(fp.corpAcct.acctType);
		fpI.setAcctNo(fp.corpAcct.acctNo);
		fpI.setBankProvince(fp.corpAcct.bankProvince);
		fpI.setBankCity(fp.corpAcct.bankCity);
		fpI.setBankDistrict(fp.corpAcct.bankDistrict);
		fpI.setBankCode(fp.corpAcct.bankCode);
		fpI.setBankName(fp.corpAcct.bankName);
		fpI.setUnionBankNo(fp.corpAcct.unionBankNo);
	}

}
