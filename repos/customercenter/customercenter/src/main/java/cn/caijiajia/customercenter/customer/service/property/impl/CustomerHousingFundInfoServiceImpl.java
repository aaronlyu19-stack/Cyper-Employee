package cn.caijiajia.customercenter.customer.service.property.impl;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerHousingFundInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerHousingFoundDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerHousingFundInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerHousingFundInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 客户公积金信息处理类
 *
 * @author 黄士民
 * @date 2024/5/18 15:33
 */
@Service
public class CustomerHousingFundInfoServiceImpl implements ICustomerPropertyInfoService {

    @Resource
    private CustomerHousingFundInfoRepo customerHousingFundInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Override
    public void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (CollectionUtils.isEmpty(customerPropertyInfoReq.getCustomerHousingFundInfoList())) {
            LogUtil.info("客户公积金数据为空", getProperty().name(), customerPropertyInfoReq);
            return;
        }
        LogUtil.info("开始保存客户公积金数据", getProperty().name(), customerPropertyInfoReq.getCustomerHousingFundInfoList());
        saveHousingFundInfo(customerPropertyInfoReq);
    }

    @Override
    public void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto) {
        List<CustomerHousingFoundDto> customerHousingFoundDtos = queryHousingFundInfo(uid, customerNo, channel);
        customerPropertyDto.setCustomerHousingFoundDtos(customerHousingFoundDtos);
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

        //记录变更日志
        recordChangLog(customerPropertyInfoReq, housingFundInfoList, CollectionUtils.isEmpty(housingFundInfoList) ? customerHousingFundInfos : updateHousingFundInfos);
    }

    private void recordChangLog(CustomerPropertyInfoReq customerPropertyInfoReq, List<CustomerHousingFundInfo> housingFundInfoList, List<CustomerHousingFundInfo> afterHousingFund) {
        // 异步添加变更记录
        snapshotService.setBeforeHousingFundInfo(housingFundInfoList);
        snapshotService.setAfterHousingFundInfo(afterHousingFund);
        snapshotService.asyncChangeLog(customerPropertyInfoReq, CollectionUtils.isEmpty(housingFundInfoList) ? ActionEnum.CUSTOMER_HOUSING_FUND_INFO : ActionEnum.CUSTOMER_HOUSING_FUND_INFO_UPDATE);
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


    /**
     * 查询公积金信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 公积金信息
     */
    private List<CustomerHousingFoundDto> queryHousingFundInfo(String uid, String customerNo, String channel) {
        List<CustomerHousingFundInfo> customerHousingFundInfo = customerHousingFundInfoRepo.queryHousingFundInfoByUidCustomerNoChannel(uid, customerNo, channel);
        List<CustomerHousingFoundDto> customerHousingFundInfoBoList = new ArrayList<>();

        Optional.ofNullable(customerHousingFundInfo).ifPresent(housingFund ->
                customerHousingFundInfo.forEach(info -> customerHousingFundInfoBoList.add(convertToHousingFundInfoBo(info))));

        return customerHousingFundInfoBoList;
    }

    /**
     * 转换为CustomerHousingFundInfoBo.HousingFund对象
     *
     * @param info  住房公积金信息
     * @return 住房公积金信息
     */
    private CustomerHousingFoundDto convertToHousingFundInfoBo(CustomerHousingFundInfo info) {
        CustomerHousingFoundDto customerHouse = new CustomerHousingFoundDto();
        BeanUtils.copyProperties(info, customerHouse);
        return customerHouse;
    }

    @Override
    public PropertyEnum getProperty() {
        return PropertyEnum.HOUSING_FUND;
    }
}
