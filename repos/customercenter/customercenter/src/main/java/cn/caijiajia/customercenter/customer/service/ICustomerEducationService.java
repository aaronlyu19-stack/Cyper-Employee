package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.req.customer.CustomerEducationReq;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;

import java.util.List;

/**
 * 学历信息处理接口
 *
 * @author 付晓飞
 * @date 2024/7/1 下午6:46
 */
public interface ICustomerEducationService {

    /**
     * 查找客户学历信息
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户学历信息
     */
    List<CustomerEducationInfo> findCustomerEducation(String uid, String channel);

    /**
     * 查找客户学历信息
     *
     * @param customerNo     客户ID
     * @return 客户学历信息
     */
    CustomerEducationInfo findCustomerEducation(String customerNo);

    /**
     * 保存客户学历
     *  如果重复，进行覆盖
     *
     * @param educationReq     客户学历请求
     * @return 保存条数
     */
    int saveCustomerEducation(CustomerEducationReq educationReq);

    /**
     * 删除客户学历
     *
     * @param uid     用户ID
     */
    void deleteByUid(String uid);
}
