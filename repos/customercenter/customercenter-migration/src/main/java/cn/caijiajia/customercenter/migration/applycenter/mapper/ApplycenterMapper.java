package cn.caijiajia.customercenter.migration.applycenter.mapper;

import cn.caijiajia.customercenter.migration.customer.po.GetCompanyInfoLog;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * applycenter数据库操作mapper
 *
 * @author 黄士民
 * @date 2024/6/27 15:08
 */
public interface ApplycenterMapper {

    /**
     * 获取客户公司资产
     *
     * @param minId
     * @param maxId
     * @return
     */
    @Select({"select \n" +
            "id,\n" +
            "uid, \n" +
            "req_ent_name as reqEntName, \n" +
            "req_credit_code as reqCreditCode, \n" +
            "ent_name as entName, \n" +
            "credit_code as creditCode, \n" +
            "ent_status as entStatus, \n" +
            "es_date as esDate, \n" +
            "open_to as openTo, \n" +
            "industry_phy_code as industryPhyCode,\n" +
            "industry_code as industryCode, \n" +
            "fr_name as frName,  \n" +
            "res_code as resCode, \n" +
            "res_msg as resMsg, \n" +
            "supplier_name as supplierName,\n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt\n" +
            "from get_company_info_log\n" +
            "where id between ${minId} and ${maxId}"})
    List<GetCompanyInfoLog> findCompanyInfo(@Param("minId") Long minId, @Param("maxId") Long maxId);
}
