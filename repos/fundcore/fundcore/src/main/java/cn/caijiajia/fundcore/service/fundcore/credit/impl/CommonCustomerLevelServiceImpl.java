package cn.caijiajia.fundcore.service.fundcore.credit.impl;

import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.service.fundcore.credit.ICustomerLevelService;
import org.springframework.stereotype.Service;

/**
 * @author liuchenglong
 * @date 2021/09/16 上午10:15
 */
@Service
public class CommonCustomerLevelServiceImpl implements ICustomerLevelService {

    @Override
    public CustomerLevelDto getCustomerLevel(CustomerLevelBo customerLevelBo) {
        return null;
    }

    @Override
    public void saveCustomerLevel(CustomerLevelDto customerLevelSaveBo) {
        // 待实现
    }
}
