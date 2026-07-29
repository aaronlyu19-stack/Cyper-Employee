package cn.caijiajia.customercenter.migration.customer.service;

import cn.caijiajia.customercenter.base.req.customer.property.CustomerCompanyInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.migration.applycenter.mapper.ApplycenterMapper;
import cn.caijiajia.customercenter.migration.customer.po.GetCompanyInfoLog;
import cn.caijiajia.customercenter.migration.customer.service.property.CustomerPropertySaveService;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户小微贷公司信息保存，数据历史数据同步
 *
 * @author 黄士民
 * @date 2024/7/22 11:28
 */
@Slf4j
@Service
public class CustomerCompanyMoveService implements IDataSynHandle<GetCompanyInfoLog> {

    @Autowired
    private ApplycenterMapper applycenterMapper;

    @Autowired
    private UserMapper userMapper;

    @Resource
    private CustomerPropertySaveService customerPropertySaveService;


    @Override
    public List<GetCompanyInfoLog> fetchData(Long minId, Long maxId) {
        // 查询小微贷客户公司信息
        List<GetCompanyInfoLog> companyInfo = applycenterMapper.findCompanyInfo(minId, maxId);
        // 根据uid进行分类
        Map<String, List<GetCompanyInfoLog>> listMap = companyInfo.stream().collect(Collectors.groupingBy(GetCompanyInfoLog::getUid));

        List<CustomerPropertyInfoReq> customerPropertyInfoReqs = new ArrayList<>();
        for (Map.Entry<String, List<GetCompanyInfoLog>> stringListEntry : listMap.entrySet()) {
            String uid = stringListEntry.getKey();
            List<GetCompanyInfoLog> value = stringListEntry.getValue();

            CustomerPropertyInfoReq customerPropertyInfoReq = new CustomerPropertyInfoReq();
            String customerNo = userMapper.selectCustomerNoByUid(uid);
            customerPropertyInfoReq.setUid(uid);
            customerPropertyInfoReq.setCustomerNo(customerNo);
            value.forEach(company -> {
                CustomerCompanyInfoForm customerCompanyInfoForm = new CustomerCompanyInfoForm();
                // 优先取查询结果的信用编码
                customerCompanyInfoForm.setUnifiedSocialCreditCode(StringUtils.isNotBlank(company.getCreditCode()) ? company.getCreditCode() : company.getReqCreditCode());
                // 企业名称
                String companyName = StringUtils.isNotBlank(company.getEntName()) ? company.getEntName() : company.getReqEntName();
                customerCompanyInfoForm.setCompanyName(companyName);
                // 法人
                customerCompanyInfoForm.setLegalName(company.getFrName());
                // 统一信用代码
                customerCompanyInfoForm.setNatureOfBusiness(covertNatureOfBusiness(companyName));
                // 成立日期
                customerCompanyInfoForm.setEstablishDate(company.getEsDate());
                // 有效期
                customerCompanyInfoForm.setExpireDate(company.getOpenTo());
                // 行业分类
                customerCompanyInfoForm.setIndustry(company.getIndustryPhyCode());
                // 行业分类编码
                customerCompanyInfoForm.setIndustryCode(company.getIndustryCode());
                // 注册日期
                customerCompanyInfoForm.setRegisterDate(company.getEsDate());
                // 登记状态
                customerCompanyInfoForm.setRegisterStatus(company.getEntStatus());
                // 供应商ID
                customerCompanyInfoForm.setSupplierName(company.getSupplierName());
                customerCompanyInfoForm.setCreatedAt(company.getCreatedAt());
                customerCompanyInfoForm.setUpdatedAt(company.getUpdatedAt());
                customerPropertyInfoReq.getCustomerCompanyInfoList().add(customerCompanyInfoForm);
            });
            customerPropertyInfoReqs.add(customerPropertyInfoReq);
        }

        customerPropertyInfoReqs.forEach(customerPropertySaveService::saveCompanyInfo);

        return companyInfo;
    }

    private String covertNatureOfBusiness(String companyName) {
        String natureOfBusiness = null;
        // 判断是否有包含企业性质
        if (companyName.contains("(") && companyName.endsWith(")")) {
            int indexOf = companyName.lastIndexOf("(");
            natureOfBusiness = companyName.substring(indexOf + 1, companyName.length() - 1);
        } else {
            if (companyName.contains("（") && companyName.endsWith("）")) {
                int indexOf = companyName.lastIndexOf("（");
                natureOfBusiness = companyName.substring(indexOf + 1, companyName.length() - 1);
            }
        }
        return natureOfBusiness;
    }

    @Override
    public boolean synData(GetCompanyInfoLog data) throws SkipSynException {
        return true;
    }
}
