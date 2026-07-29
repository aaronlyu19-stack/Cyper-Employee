package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.feignclient.LbsdataFeignClient;
import cn.caijiajia.customercenter.customer.feignclient.reps.LbsInfoBO;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.customercenter.customer.service.impl.CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_CUSTOMER_KEY;
import static cn.caijiajia.customercenter.customer.service.impl.CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_UID_KEY;

/**
 * 客户数据修复服务
 *
 * @author 付晓飞
 * @date 2024/11/4 17:01
 */
@Service
public class CustomerFixService {

    @Autowired
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Autowired
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Autowired
    private LbsdataFeignClient lbsdataFeignClient;

    @Autowired
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Resource
    private CommonConfigs commonConfigs;

    /**
     * 客户申请地址修复
     *
     * @param mainInfo          客户主信息
     * @param channelInfoList   客户渠道信息
     */
    @Transactional(transactionManager = "transactionManager0")
    public void fixCustomerApplyAddress(CustomerMainInfo mainInfo, List<CustomerChannelInfo> channelInfoList) {
        // 非数禾环境不做修复
        if (commonConfigs.getIsCqxdOrZhx() != 0) {
            return;
        }
        if (mainInfo == null) {
            return;
        }
        Long applyAddressId = mainInfo.getApplyAddressId();
        CustomerAddressInfo addressInfo = null;
        if (applyAddressId != null) {
            addressInfo = customerAddressInfoRepo.findByPrimaryKey(applyAddressId);
        }
        String uid = mainInfo.getUid();
        if (applyAddressId == null || addressInfo == null) {
            LbsInfoBO lbsInfoBO = getAddress(uid);
            if (lbsInfoBO == null) {
                return;
            }
            if (CollectionUtils.isEmpty(channelInfoList)) {
                channelInfoList = customerChannelInfoRepo.findByUid(uid);
            }
            String channel = "HB";
            Optional<CustomerChannelInfo> channelInfo = channelInfoList.stream().max(Comparator.comparing(CustomerChannelInfo::getUpdatedAt));
            if (channelInfo.isPresent()) {
                // 渠道信息修复
                CustomerChannelInfo customerChannelInfo = channelInfo.get();
                channel = customerChannelInfo.getChannel();
                CustomerChannelInfo updateChannelInfo = buildCustomerChannelInfo(lbsInfoBO);
                updateChannelInfo.setId(channelInfo.get().getId());
                customerChannelInfoRepo.updateByPrimaryKey(updateChannelInfo);
            }
            addressInfo = CustomerAddressInfo.builder()
                    .address(lbsInfoBO.getAddress())
                    .uid(uid)
                    .channel(channel)
                    .customerNo(mainInfo.getCustomerNo())
                    .addressType(CustomerAddressType.APPLY_LBS_ADDRESS.getDesc())
                    .city(lbsInfoBO.getCity())
                    .province(lbsInfoBO.getProvince())
                    .countryTown(lbsInfoBO.getDistrict())
                    .latitude(lbsInfoBO.getParallel())
                    .longitude(lbsInfoBO.getMeridian()).build();
            customerAddressInfoRepo.save(addressInfo);
            mainInfo.setApplyAddressId(addressInfo.getId());
            customerMainInfoRepo.updateByPrimaryKey(CustomerMainInfo.builder().applyAddressId(addressInfo.getId()).id(mainInfo.getId()).build());
            redisOperationHelper.delete(CUSTOMER_MAIN_INFO_UID_KEY + uid, CUSTOMER_MAIN_INFO_CUSTOMER_KEY + mainInfo.getCustomerNo());
            return;
        }

        if (StringUtils.isBlank(addressInfo.getAddress())) {
            LbsInfoBO lbsInfoBO = getAddress(uid);
            if (lbsInfoBO != null) {
                CustomerAddressInfo addressFix = CustomerAddressInfo.builder()
                        .address(lbsInfoBO.getAddress())
                        .province(lbsInfoBO.getProvince())
                        .city(lbsInfoBO.getCity())
                        .countryTown(lbsInfoBO.getDistrict())
                        .id(addressInfo.getId()).build();
                if (StringUtils.isBlank(addressInfo.getLatitude()) || StringUtils.isBlank(addressInfo.getLongitude())) {
                    addressFix.setLatitude(lbsInfoBO.getParallel());
                    addressFix.setLongitude(lbsInfoBO.getMeridian());
                }
                customerAddressInfoRepo.updateByPrimaryKey(addressFix);
                Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
                condition.and().andEqual(CustomerChannelInfo::getUid, uid).andEqual(CustomerChannelInfo::getChannel, addressInfo.getChannel());
                CustomerChannelInfo channelInfoFix = CustomerChannelInfo.builder()
                        .detailAddress(lbsInfoBO.getAddress())
                        .city(addressFix.getCity())
                        .province(addressFix.getProvince())
                        .countryTown(addressFix.getCountryTown())
                        .latitude(addressFix.getLatitude())
                        .longitude(addressFix.getLongitude()).build();
                customerChannelInfoRepo.update(channelInfoFix, condition);
            }
        }
    }

    /**
     * 获取地址信息：
     *  通过请求lbsdata服务获取，如果结果为空则返回null
     *
     * @param uid   用户uid
     * @return  地址信息
     */
    private LbsInfoBO getAddress(String uid) {
        LbsInfoBO lbsInfoBO = lbsdataFeignClient.getLbsByUid(uid);
        if (lbsInfoBO != null && lbsInfoBO.getAddress() != null && !"null".equals(lbsInfoBO.getAddress())) {
            String province = lbsInfoBO.getProvince() == null ? "" : lbsInfoBO.getProvince();
            String city = lbsInfoBO.getCity() == null ? "" : lbsInfoBO.getCity();
            String district = lbsInfoBO.getDistrict() == null ? "" : lbsInfoBO.getDistrict();
            lbsInfoBO.setAddress(province + city + district + lbsInfoBO.getAddress());
            return lbsInfoBO;
        }
        return null;
    }

    /**
     * 构造渠道信息中的地址消息
     *
     * @param lbsInfoBO  地址信息
     * @return  渠道信息
     */
    private CustomerChannelInfo buildCustomerChannelInfo(LbsInfoBO lbsInfoBO) {
        CustomerChannelInfo customerChannelInfo = new CustomerChannelInfo();
        customerChannelInfo.setDetailAddress(lbsInfoBO.getAddress());
        customerChannelInfo.setCity(lbsInfoBO.getCity());
        customerChannelInfo.setProvince(lbsInfoBO.getProvince());
        customerChannelInfo.setCountryTown(lbsInfoBO.getDistrict());
        customerChannelInfo.setLatitude(lbsInfoBO.getParallel());
        customerChannelInfo.setLongitude(lbsInfoBO.getMeridian());
        return customerChannelInfo;
    }

}
