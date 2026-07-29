package cn.caijiajia.customercenter.customer.service.property.impl;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerHouseDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerHouseInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerHouseInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 房产信息处理类
 *
 * @author 黄士民
 * @date 2024/5/18 15:32
 */
@Service
public class CustomerHouseInfoServiceImpl implements ICustomerPropertyInfoService {

    @Resource
    private CustomerHouseInfoRepo customerHouseInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Override
    public void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (CollectionUtils.isEmpty(customerPropertyInfoReq.getCustomerHouseInfoList())) {
            LogUtil.info("客户房产数据为空", getProperty().name(), customerPropertyInfoReq);
            return;
        }
        LogUtil.info("开始保存客户房产数据", getProperty().name(), customerPropertyInfoReq.getCustomerHouseInfoList());
        saveHouseInfo(customerPropertyInfoReq);
    }

    @Override
    public void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto) {
        List<CustomerHouseDto> customerHouseDtos = queryHouseInfo(uid, customerNo, channel);
        customerPropertyDto.setCustomerHouseDtos(customerHouseDtos);
    }

    /**
     * 房产信息始终为新增
     *
     * @param customerPropertyInfoReq 房产信息
     */
    private void saveHouseInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();
        List<CustomerHouseInfo> customerHouseInfos = new ArrayList<>();
        customerPropertyInfoReq.getCustomerHouseInfoList().forEach(house -> {
            CustomerHouseInfo customerHouseInfo = new CustomerHouseInfo();
            BeanUtils.copyProperties(house, customerHouseInfo);
            // 设置参数
            customerHouseInfo.setUid(uid);
            customerHouseInfo.setCustomerNo(customerNo);
            customerHouseInfo.setChannel(channel);
            customerHouseInfos.add(customerHouseInfo);
        });

        // 批量保存信息
        customerHouseInfoRepo.saveAllByHints(customerHouseInfos, null);

        // 异步添加变更记录
        snapshotService.setAfterHouseInfo(customerHouseInfos);
        snapshotService.asyncChangeLog(customerPropertyInfoReq, ActionEnum.CUSTOMER_HOUSE_INFO);
    }

    /**
     * 查询房产信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 房产信息
     */
    private List<CustomerHouseDto> queryHouseInfo(String uid, String customerNo, String channel) {
        List<CustomerHouseInfo> customerHouseInfo = customerHouseInfoRepo.queryHouseInfoByUidCustomerNoChannel(uid, customerNo, channel);
        List<CustomerHouseDto> customerHouseInfoBoList = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(customerHouseInfo)) {
            customerHouseInfo.forEach(info -> {
                CustomerHouseDto houseInfo = convertToHouseInfoBo(info);
                customerHouseInfoBoList.add(houseInfo);
            });
        }
        return customerHouseInfoBoList;
    }

    /**
     * 转换为CustomerHouseInfoBo.HouseInfo对象
     *
     * @param info 数据库对象
     * @return 房产属性
     */
    private CustomerHouseDto convertToHouseInfoBo(CustomerHouseInfo info) {
        CustomerHouseDto customerHouse = new CustomerHouseDto();
        BeanUtils.copyProperties(info, customerHouse);
        return customerHouse;
    }

    @Override
    public PropertyEnum getProperty() {
        return PropertyEnum.HOUSE;
    }
}
