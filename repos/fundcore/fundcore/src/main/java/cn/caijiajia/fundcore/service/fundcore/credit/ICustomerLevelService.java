package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;

/**
 * 客户等级接口
 *
 * @author liuchenglong
 * @date 2021/09/16 上午10:10
 */
public interface ICustomerLevelService {

    /**
     * 获取客户等级
     *
     * @param customerLevelBo 客户等级查询
     * @return 客户等级
     */
    CustomerLevelDto getCustomerLevel(CustomerLevelBo customerLevelBo);

    /**
     * 保存客户等级
     *
     * @param customerLevelSaveBo 待保存的客户等级信息
     */
    void saveCustomerLevel(CustomerLevelDto customerLevelSaveBo);
}
