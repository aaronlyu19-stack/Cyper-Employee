package cn.caijiajia.customercenter.migration.customer.service.property;

import cn.caijiajia.customercenter.base.req.customer.property.CustomerHousingFundInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.customer.po.CustomerCompanyInfo;
import cn.caijiajia.customercenter.customer.po.CustomerHouseInfo;
import cn.caijiajia.customercenter.customer.po.CustomerHousingFundInfo;
import cn.caijiajia.customercenter.customer.po.CustomerVehicleInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerCompanyInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerHouseInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerHousingFundInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerVehicleInfoRepo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @author 黄士民
 * @date 2024/8/1 11:14
 */
@Service
public class CustomerPropertySaveService {

    @Autowired
    private CustomerCompanyInfoRepo customerCompanyInfoRepo;

    @Autowired
    private CustomerHouseInfoRepo customerHouseInfoRepo;

    @Autowired
    private CustomerHousingFundInfoRepo customerHousingFundInfoRepo;

    @Autowired
    private CustomerVehicleInfoRepo customerVehicleInfoRepo;

    /**
     * 保存车辆、公积金、房产资产信息
     *
     * @param customerPropertyInfoReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void savePropertyInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        saveHouseInfo(customerPropertyInfoReq);
        saveHousingFundInfo(customerPropertyInfoReq);
        saveCustomerVehicleInfo(customerPropertyInfoReq);
    }

    /**
     * 保存公司信息
     *
     * @param customerPropertyInfoReq
     */
    public void saveCompanyInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (customerPropertyInfoReq.getCustomerCompanyInfoList().isEmpty()) {
            return;
        }
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();
        List<CustomerCompanyInfo> customerCompanyInfos = customerPropertyInfoReq.getCustomerCompanyInfoList().stream().map(companyInfoBo -> {
            CustomerCompanyInfo customerCompanyInfo = new CustomerCompanyInfo();
            // 将公司属性copy一份
            BeanUtils.copyProperties(companyInfoBo, customerCompanyInfo);
            // 设置uid，customerNo，channel字段
            customerCompanyInfo.setUid(uid);
            customerCompanyInfo.setCustomerNo(customerNo);
            customerCompanyInfo.setChannel(channel);
            return customerCompanyInfo;
        }).collect(Collectors.toList());
        // 批量保存信息
        customerCompanyInfoRepo.saveAllByHints(customerCompanyInfos, null);
    }

    /**
     * 房产信息始终为新增
     *
     * @param customerPropertyInfoReq 房产信息
     */
    private void saveHouseInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (customerPropertyInfoReq.getCustomerHouseInfoList().isEmpty()) {
            return;
        }
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();
        List<CustomerHouseInfo> customerHouseInfos = new ArrayList<>();
        customerPropertyInfoReq.getCustomerHouseInfoList().forEach(house -> {
            List<CustomerHouseInfo> localHouseInfo = customerHouseInfoRepo.findHouseInfoByUidAndProperty(uid, house.getHouseProperty());
            // 房产为空，才新增
            if (CollectionUtils.isEmpty(localHouseInfo) || localHouseInfo
                    .stream()
                    .allMatch(h -> house.getCreatedAt().getTime() != h.getCreatedAt().getTime())) {
                CustomerHouseInfo customerHouseInfo = new CustomerHouseInfo();
                BeanUtils.copyProperties(house, customerHouseInfo);
                // 设置参数
                customerHouseInfo.setUid(uid);
                customerHouseInfo.setCustomerNo(customerNo);
                customerHouseInfo.setChannel(channel);
                customerHouseInfos.add(customerHouseInfo);
            }
        });

        if (!customerHouseInfos.isEmpty()) {
            // 批量保存信息
            customerHouseInfoRepo.saveAllByHints(customerHouseInfos, null);
        }


    }

    /**
     * 对公积金信息保存和更新的操作，正常来说一个人只会有一条公积金记录，公积金表始终保持一条记录
     * <p>
     * 在客户中心中，新增公积金授权编码字段，记录该属性，该属性为二级信息，且区分渠道。单一渠道下发生变更，为替换逻辑。
     * <p>
     * 当根据uid + customerNo查询公积金信息时
     * 如为空，则进行新增操作
     * <p>
     * 如不为空，则全部进行更新操作。
     *
     * @param customerPropertyInfoReq
     */
    private void saveHousingFundInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (customerPropertyInfoReq.getCustomerHousingFundInfoList().isEmpty()) {
            return;
        }
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();

        List<CustomerHousingFundInfo> customerHousingFundInfos = new ArrayList<>();

        List<CustomerHousingFundInfo> updateHousingFundInfos = new ArrayList<>();

        List<CustomerHousingFundInfo> housingFundInfoList = customerHousingFundInfoRepo.queryHousingFundInfoByUidCustomerNoChannel(uid, customerNo, channel);

        Map<String, CustomerHousingFundInfo> housingFundInfoMap = housingFundInfoList.stream().collect(Collectors.toMap(CustomerHousingFundInfo::getChannel, Function.identity()));

        customerPropertyInfoReq.getCustomerHousingFundInfoList().forEach(housing -> {
            CustomerHousingFundInfo housingFundInfo = buildNewCustomerHousingFund(housing, uid, customerNo, channel);

            if (MapUtils.isEmpty(housingFundInfoMap) || !housingFundInfoMap.containsKey(channel)) {
                customerHousingFundInfos.add(housingFundInfo);
            } else {
                // 更新公积金信息
                CustomerHousingFundInfo customerHousingFundInfo = housingFundInfoMap.get(channel);
                housingFundInfo.setId(customerHousingFundInfo.getId());
                updateHousingFundInfos.add(housingFundInfo);
            }
        });

        customerHousingFundInfos.forEach(customerHousingFundInfoRepo::save);
        updateHousingFundInfos.forEach(customerHousingFundInfoRepo::updateByPrimaryKey);

    }

    /**
     * 保存或更新车辆信息
     * <p>
     * 根据uid + customerNo查询客户车辆信息
     * <p>
     * 如为空则进行新增操作
     * <p>
     * 如不为空，并且车牌号或车辆识别代号或发动机号码与现有信息相同，则做更新操作
     *
     * @param customerPropertyInfoReq
     */
    private void saveCustomerVehicleInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (customerPropertyInfoReq.getCustomerVehicleInfoList().isEmpty()) {
            return;
        }
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();

        List<CustomerVehicleInfo> dbVehicleInfos = customerVehicleInfoRepo.queryVehicleInfoByUidCustomerNoChannel(uid, customerNo, channel);

        // 先判处车牌号为空的数据，再group
        Map<String, CustomerVehicleInfo> vehicleInfoMap = dbVehicleInfos.stream().filter(v -> StringUtils.isNotBlank(v.getVehicleNo())).collect(toMap(CustomerVehicleInfo::getVehicleNo, Function.identity()));

        List<CustomerVehicleInfo> customerVehicleInfos = new ArrayList<>();

        List<CustomerVehicleInfo> updateVehicleInfos = new ArrayList<>();

        customerPropertyInfoReq.getCustomerVehicleInfoList().forEach(vehicle -> {
            CustomerVehicleInfo customerVehicleInfo = new CustomerVehicleInfo();
            BeanUtils.copyProperties(vehicle, customerVehicleInfo);
            customerVehicleInfo.setUid(uid);
            customerVehicleInfo.setCustomerNo(customerNo);
            customerVehicleInfo.setChannel(channel);

            // 车牌号不存在 或者 不包含车牌号，执行新增操作
            if (MapUtils.isEmpty(vehicleInfoMap) || !vehicleInfoMap.containsKey(vehicle.getVehicleNo())) {
                customerVehicleInfos.add(customerVehicleInfo);
            } else {
                // 获取车牌号数据
                CustomerVehicleInfo vehicleInfo = vehicleInfoMap.get(vehicle.getVehicleNo());
                // 如若车牌号或车辆识别代号或发动机号码与现有信息相同，则做更新操作
                if (StringUtils.equals(vehicleInfo.getVehicleNo(), vehicle.getVehicleNo())
                        || StringUtils.equals(vehicleInfo.getEngineNo(), vehicle.getEngineNo())
                        || StringUtils.equals(vehicleInfo.getVehicleIdentificationNumber(), vehicle.getVehicleIdentificationNumber())) {
                    customerVehicleInfo.setId(vehicleInfo.getId());
                    updateVehicleInfos.add(customerVehicleInfo);
                } else {
                    customerVehicleInfos.add(customerVehicleInfo);
                }
            }
        });

        // 新增操作
        customerVehicleInfos.forEach(customerVehicleInfoRepo::save);
        // 更新操作
        updateVehicleInfos.forEach(customerVehicleInfoRepo::updateByPrimaryKey);

    }

    /**
     * 构造一个新的公积金info类
     *
     * @param housing    上游传的公积金信息
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @param channel    客户渠道
     * @return
     */
    private CustomerHousingFundInfo buildNewCustomerHousingFund(CustomerHousingFundInfoForm housing, String uid, String customerNo, String channel) {
        CustomerHousingFundInfo customerHouseInfo = new CustomerHousingFundInfo();
        BeanUtils.copyProperties(housing, customerHouseInfo);
        customerHouseInfo.setUid(uid);
        customerHouseInfo.setCustomerNo(customerNo);
        customerHouseInfo.setChannel(channel);
        return customerHouseInfo;
    }
}
