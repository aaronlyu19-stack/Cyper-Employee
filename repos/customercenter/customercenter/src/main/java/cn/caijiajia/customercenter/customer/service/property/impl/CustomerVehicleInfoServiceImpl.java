package cn.caijiajia.customercenter.customer.service.property.impl;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerVehicleDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerVehicleInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerVehicleInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

/**
 * 客户车辆资产处理类
 *
 * @author 黄士民
 * @date 2024/5/18 15:33
 */
@Service
public class CustomerVehicleInfoServiceImpl implements ICustomerPropertyInfoService {

    @Resource
    private CustomerVehicleInfoRepo customerVehicleInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Override
    public void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (CollectionUtils.isEmpty(customerPropertyInfoReq.getCustomerVehicleInfoList())) {
            LogUtil.info("客户车辆数据为空", getProperty().name(), customerPropertyInfoReq);
            return;
        }
        LogUtil.info("开始保存客户车辆数据", getProperty().name(), customerPropertyInfoReq.getCustomerVehicleInfoList());
        saveCustomerVehicleInfo(customerPropertyInfoReq);

    }

    @Override
    public void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto) {
        List<CustomerVehicleDto> customerVehicleDtos = queryCustomerVehicleInfo(uid, customerNo, channel);
        customerPropertyDto.setCustomerVehicleDtos(customerVehicleDtos);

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
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();

        List<CustomerVehicleInfo> dbVehicleInfos = customerVehicleInfoRepo.queryVehicleInfoByUidCustomerNoChannel(uid, customerNo, channel);

        Map<String, CustomerVehicleInfo> vehicleInfoMap = dbVehicleInfos.stream().filter(v -> StringUtils.isNotBlank(v.getVehicleNo())).collect(toMap(CustomerVehicleInfo::getVehicleNo, Function.identity()));

        List<CustomerVehicleInfo> customerVehicleInfos = new ArrayList<>();

        List<CustomerVehicleInfo> updateVehicleInfos = new ArrayList<>();
        customerPropertyInfoReq.getCustomerVehicleInfoList().forEach(vehicle -> {
            CustomerVehicleInfo customerVehicleInfo = new CustomerVehicleInfo();
            BeanUtils.copyProperties(vehicle, customerVehicleInfo);
            customerVehicleInfo.setUid(uid);
            customerVehicleInfo.setCustomerNo(customerNo);
            customerVehicleInfo.setChannel(channel);

            if (MapUtils.isEmpty(vehicleInfoMap) || !vehicleInfoMap.containsKey(vehicle.getVehicleNo())) {
                customerVehicleInfos.add(customerVehicleInfo);
            } else {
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
        customerVehicleInfos.forEach(customerVehicleInfoRepo::save);
        updateVehicleInfos.forEach(customerVehicleInfoRepo::updateByPrimaryKey);

        recordChangLog(customerPropertyInfoReq, dbVehicleInfos, CollectionUtils.isEmpty(updateVehicleInfos) ? customerVehicleInfos : updateVehicleInfos);
    }

    private void recordChangLog(CustomerPropertyInfoReq customerPropertyInfoReq, List<CustomerVehicleInfo> dbVehicleInfos, List<CustomerVehicleInfo> afterVehicleInfo) {
        // 异步添加变更记录
        snapshotService.setBeforeVehicleInfo(dbVehicleInfos);
        snapshotService.setAfterVehicleInfo(afterVehicleInfo);
        snapshotService.asyncChangeLog(customerPropertyInfoReq, CollectionUtils.isEmpty(dbVehicleInfos) ? ActionEnum.CUSTOMER_VEHICLE_INFO : ActionEnum.CUSTOMER_VEHICLE_INFO_UPDATE);
    }

    /**
     * 查询客户车辆信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 车辆信息
     */
    private List<CustomerVehicleDto> queryCustomerVehicleInfo(String uid, String customerNo, String channel) {
        List<CustomerVehicleInfo> customerVehicleInfos = customerVehicleInfoRepo.queryVehicleInfoByUidCustomerNoChannel(uid, customerNo, channel);
        List<CustomerVehicleDto> vehicleList = new ArrayList<>();

        Optional.ofNullable(customerVehicleInfos).ifPresent(vehicle -> vehicle.forEach(info -> vehicleList.add(convertToVehicleInfoBo(info))));

        return vehicleList;
    }

    /**
     * 转换为CustomerVehicleInfoBo.Vehicle对象
     *
     * @param info      车辆信息
     * @return  车辆信息
     */
    private CustomerVehicleDto convertToVehicleInfoBo(CustomerVehicleInfo info) {
        CustomerVehicleDto vehicle = new CustomerVehicleDto();
        BeanUtils.copyProperties(info, vehicle);
        return vehicle;
    }

    @Override
    public PropertyEnum getProperty() {
        return PropertyEnum.VEHICLE;
    }
}
