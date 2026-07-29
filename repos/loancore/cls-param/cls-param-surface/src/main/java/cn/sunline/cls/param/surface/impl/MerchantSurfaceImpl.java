package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.def.Account;
import cn.sunline.cls.param.def.MerchantPartner;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IMerchantSurface;
import cn.sunline.cls.param.surface.api.protocol.item.MerchantItem;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 商户服务实现
 * </p>
 * 
 * @version 1.0 2017年3月13日 Zcoup 修改内容:初版
 */
@Service
public class MerchantSurfaceImpl implements IMerchantSurface {
	
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ParameterFacility facility;

	//查询列表以及条件查询
    @Override
    public FetchResponse<?> queryMerchantPaging(FetchRequest request, Class<?> clazz) {
        // 获取全部数据
        List<MerchantPartner> merchants = new ArrayList<MerchantPartner>();
        if (StringUtils.isNotBlank(request.getParameter("merPartnerCd")) && StringUtils.isBlank(request.getParameter("merPartnerCd"))) {
            // 有且只有code参数时，根据code查询
            MerchantPartner mer = facility.retrieveParameterObject(request.getParameter("merPartnerCd").trim(), MerchantPartner.class);
            if (null != mer)
                merchants.add(mer);
        } else {
            // 当有name参数存在时，没有根据name获取的方法，只能遍历排除
            merchants = facility.retrieveParameterObjectList(MerchantPartner.class);
        }
        List<MerchantItem> merchantItems = new ArrayList<MerchantItem>();
        if (null != merchants && merchants.size() > 0) {
            for (MerchantPartner merchant : merchants) {
                if (StringUtils.isNotBlank(request.getParameter("merPartnerCd")) && !merchant.merPartnerCd.contains(request.getParameter("merPartnerCd").trim()))
                    continue;
                if (StringUtils.isNotBlank(request.getParameter("merPartnerName")) && !merchant.merPartnerName.contains(request.getParameter("merPartnerName").trim()))
                    continue;
                MerchantItem merchantItem = this.conversionToPage(merchant);
                merchantItems.add(merchantItem);
            }
        }
        FetchResponse<MerchantItem> fetch = new FetchResponse<>();
        fetch.setRows(merchantItems);
        fetch.setTotal(merchantItems.size());
        return fetch;
    }

    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#save(cn.sunline.cls.param.surface.api.protocol.item.MerchantItem)
     */
    @Override
    @Transactional
    public void save(MerchantItem merchantItem) {
        logger.debug("保存商户数据merPartnerCd={}", merchantItem.getMerPartnerCd());
        MerchantPartner merchant = this.conversionToDb(merchantItem);
        facility.addNewParameter(merchant.merPartnerCd, merchant.merPartnerName, merchant);
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#queryByMerchantCd(java.lang.String)
     */
    @Override
    public MerchantItem queryByMerPartnerCd(String merPartnerCd) {
        MerchantPartner merchant = facility.retrieveParameterObject(merPartnerCd, MerchantPartner.class);
        if (null == merchant) {
            logger.debug("查询：找不到商户，merPartnerCd={}", merPartnerCd);
            throw new ProcessException("查询：找不到商户，merPartnerCd=" + merPartnerCd);
        }
        MerchantItem item = this.conversionToPage(merchant);
        return item;
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#edit(cn.sunline.cls.param.surface.api.protocol.item.MerchantItem)
     */
    @Override
    @Transactional
    public void edit(MerchantItem merchantItem) {
        MerchantPartner merchant = facility.retrieveParameterObject(merchantItem.getMerPartnerCd(), MerchantPartner.class);
        if (null == merchant) {
            logger.debug("修改：找不到商户，merPartnerCd={}", merchantItem.getMerPartnerCd());
            throw new ProcessException("修改：找不到商户，merPartnerCd=" + merchantItem.getMerPartnerCd());
        }
        merchant = this.conversionToDb(merchantItem);
        facility.updateParameterObject(merchant.merPartnerCd, merchant.merPartnerName, merchant);
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#del(java.lang.String[])
     */
    @Override
    @Transactional
    public void del(String[] codes) {
        if (null != codes && codes.length > 0) {
            for (String code : codes) {
                facility.deleteParameterObject(code, MerchantPartner.class);
            }
        } else {
            logger.debug("删除出错：没有传入商户数据");
            throw new ProcessException("删除出错：没有传入商户数据");
        }
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#isOccupied(java.lang.String)
     */
    @Override
    public Boolean isOccupied(String merPartnerCd) {
        MerchantPartner merchant = facility.retrieveParameterObject(merPartnerCd, MerchantPartner.class);
        logger.debug("商户merPartnerCd={}{}", merPartnerCd, null==merchant?"可用":"已被占用");
        return null==merchant?false:true;
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.param.surface.api.IMerchantSurface#getMerchantCodeAndNameMap()
     */
    @Override
    public Map<String, String> getMerchantCodeAndNameMap() {
        List<MerchantPartner> list = facility.retrieveParameterObjectList(MerchantPartner.class);
        Map<String, String> map = new HashMap<String, String>();
        if (list.size() > 0) {
            for (MerchantPartner mer : list) {
                map.put(mer.merPartnerCd, mer.merPartnerName);
            }
        }
        return map;
    }
    
    /** 
     * <p>转换成定义对象</p>
     * <p>date：2017年6月9日下午8:08:03</p>
     * @author Zcoup
     * @param merchant
     * @return
     */
    private MerchantItem conversionToPage(MerchantPartner merchant) {
        MerchantItem item = new MerchantItem();
        // 基本信息
        item.setMerPartnerCd(merchant.merPartnerCd);
        item.setMerPartnerName(merchant.merPartnerName);
        item.setOrgCode(merchant.orgCode);
        item.setBizLicenseNo(merchant.bizLicenseNo);
        item.setTaxRegistrationNo(merchant.taxRegistrationNo);
        item.setBizScope(merchant.bizScope);
        item.setMerPartnerType(merchant.merPartnerType);
        item.setCooperateState(merchant.cooperateState);
        item.setProvince(merchant.province);
        item.setCity(merchant.city);
        item.setDistrict(merchant.district);
        item.setAddress(merchant.address);
        item.setLegalRepresent(merchant.legalRepresent);
        item.setPeriodOfValidity(merchant.periodOfValidity);
        item.setEmail(merchant.email);
        item.setContactPerson(merchant.contactPerson);
        item.setContactPersonPhone(merchant.contactPersonPhone);
        item.setFax(merchant.fax);
        // 对公账户
        item.setAcctType(merchant.corpAcct.acctType);
        item.setAcctNo(merchant.corpAcct.acctNo);
        item.setAcctName(merchant.corpAcct.acctName);
        item.setBankCode(merchant.corpAcct.bankCode);
        item.setBankName(merchant.corpAcct.bankName);
        item.setUnionBankNo(merchant.corpAcct.unionBankNo);
        return item;
    }
    
    /** 
     * <p>私有方法：转换成数据库对象</p>
     * <p>date：2017年6月9日下午7:59:17</p>
     * @author Zcoup
     * @param merchantItem
     * @return
     */
    private MerchantPartner conversionToDb(MerchantItem merchantItem) {
        MerchantPartner mer = new MerchantPartner();
        // 基本信息
        mer.merPartnerCd = merchantItem.getMerPartnerCd();
        mer.merPartnerName = merchantItem.getMerPartnerName();
        mer.orgCode = merchantItem.getOrgCode();
        mer.bizLicenseNo = merchantItem.getBizLicenseNo();
        mer.taxRegistrationNo = merchantItem.getTaxRegistrationNo();
        mer.bizScope = merchantItem.getBizScope();
        mer.merPartnerType = merchantItem.getMerPartnerType();
        mer.cooperateState = merchantItem.getCooperateState();
        mer.province = merchantItem.getProvince();
        mer.city = merchantItem.getCity();
        mer.district = merchantItem.getDistrict();
        mer.address = merchantItem.getAddress();
        mer.legalRepresent = merchantItem.getLegalRepresent();
        mer.periodOfValidity = merchantItem.getPeriodOfValidity();
        mer.email = merchantItem.getEmail();
        mer.contactPerson = merchantItem.getContactPerson();
        mer.contactPersonPhone = merchantItem.getContactPersonPhone();
        mer.fax = merchantItem.getFax();
        // 对公账户
        Account corpAcct = new Account();
        corpAcct.acctType = merchantItem.getAcctType();
        corpAcct.acctNo = merchantItem.getAcctNo();
        corpAcct.acctName = merchantItem.getAcctName();
        corpAcct.bankCode = merchantItem.getBankCode();
        corpAcct.bankName = merchantItem.getBankName();
        corpAcct.unionBankNo = merchantItem.getUnionBankNo();
        mer.corpAcct = corpAcct;
        return mer;
    }
}
