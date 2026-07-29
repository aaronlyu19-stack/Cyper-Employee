package cn.caijiajia.fundcore.feign.customercenter.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户公司信息
 *
 * @author 黄士民
 * @date 2025/11/4 20:14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCompanyInfoBo {

    private String creditCode;
    private String entName;
    private String industryPhyCode;
    private String reqEntName;
    private String entNameOcr;
    private String entStatus;
    private String reqCreditCode;
    private String frName;
    private String industryCode;
    private String creditCodeOcr;
    private String esDate;
    private String openTo;
}

/**
 *     if (Objects.nonNull(company)) {
 *     resultMap.put("creditCode", company.unifiedSocialCreditCode)
 *     resultMap.put("entName", company.companyName)
 *     resultMap.put("industryPhyCode", company.industry)
 *     resultMap.put("reqEntName", company.companyName)
 *     resultMap.put("entNameOcr", company.companyName)
 *     resultMap.put("entStatus", company.registerStatus)
 *     resultMap.put("reqCreditCode", company.unifiedSocialCreditCode)
 *     resultMap.put("frName", company.legalName)
 *     resultMap.put("industryCode", company.industryCode)
 *     resultMap.put("creditCodeOcr", company.unifiedSocialCreditCode)
 *     SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
 *     resultMap.put("esDate",  company.establishDate ? sdf.format(new Date(company.establishDate)) : null)
 *     resultMap.put("openTo",  company.expireDate ? sdf.format(new Date(company.expireDate)) : null)
 * }
 */
