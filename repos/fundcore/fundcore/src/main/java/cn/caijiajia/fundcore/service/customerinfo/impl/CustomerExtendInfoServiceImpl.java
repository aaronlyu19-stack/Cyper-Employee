package cn.caijiajia.fundcore.service.customerinfo.impl;

import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.domain.CustomerExtendInfo;
import cn.caijiajia.fundcore.domain.CustomerExtendInfoExample;
import cn.caijiajia.fundcore.mapper.CustomerExtendInfoMapper;
import cn.caijiajia.fundcore.service.customerinfo.CustomerExtendInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author liuchenglong
 * @date 2021/09/28 下午2:44
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerExtendInfoServiceImpl implements CustomerExtendInfoService {

    private final CustomerExtendInfoMapper customerExtendInfoMapper;

    @Override
    public CustomerExtendInfo getLastRecord(String uid, String bank) {
        CustomerExtendInfoExample extendInfoExample = new CustomerExtendInfoExample();
        extendInfoExample.createCriteria().andUidEqualTo(uid).andFundEqualTo(bank);
        extendInfoExample.setOrderByClause("updated_at desc limit 1");
        List<CustomerExtendInfo> customerExtendInfoList =
                customerExtendInfoMapper.selectByExampleWithBLOBs(extendInfoExample);
        return customerExtendInfoList.stream().findFirst().orElse(null);
    }

    @Override
    public void saveCustomerLevelByUidBank(CustomerLevelDto customerLevelSaveBo) {
        String uid = customerLevelSaveBo.getUid();
        String bank = customerLevelSaveBo.getBank();
        Date now = new Date();
        CustomerExtendInfo customerExtendInfo = CustomerExtendInfo.builder()
                .customerLevel(customerLevelSaveBo.getCustomerLevel())
                .customerLevelDesc(customerLevelSaveBo.getCustomerLevelDesc())
                .updatedAt(now).build();
        if (Objects.nonNull(customerLevelSaveBo.getCustomerExtendInfoId())) {
            customerExtendInfo.setId(customerLevelSaveBo.getCustomerExtendInfoId());
            customerExtendInfoMapper.updateByPrimaryKeySelective(customerExtendInfo);
            return;
        }
        customerExtendInfo.setUid(uid);
        customerExtendInfo.setFund(bank);
        customerExtendInfo.setCreatedAt(now);
        customerExtendInfoMapper.insertSelective(customerExtendInfo);
    }
}
