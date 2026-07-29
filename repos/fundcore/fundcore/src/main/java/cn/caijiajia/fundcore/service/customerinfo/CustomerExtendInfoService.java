package cn.caijiajia.fundcore.service.customerinfo;

import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.domain.CustomerExtendInfo;

/**
 * @author liuchenglong
 * @date 2021/09/28 下午2:40
 */
public interface CustomerExtendInfoService {

    /**
     * 获取最新的一条纪录
     *
     * @param uid  用户 UID
     * @param bank 资方
     * @return 最新的一条纪录
     */
    CustomerExtendInfo getLastRecord(String uid, String bank);

    /**
     * 根据 UID 及 bank 更新客户等级信息
     *
     * @param customerLevelSaveBo 客户等级相关信息
     */
    void saveCustomerLevelByUidBank(CustomerLevelDto customerLevelSaveBo);
}
