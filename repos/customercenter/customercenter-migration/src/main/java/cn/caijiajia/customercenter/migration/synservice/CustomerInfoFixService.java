package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.migration.synhandle.customer.UserApplyInfoSynHandle.parseAndSetAddresses;

/**
 * 客户信息修复服务
 *
 * @author 付晓飞
 * @date 2024/10/1 上午10:34
 */
@Component
public class CustomerInfoFixService {

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private UserApplyChannelInfoMapper userApplyChannelInfoMapper;

    @Resource
    private UserApplyInfoMapper userApplyInfoMapper;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    /**
     * 地址修复
     *
     * @param mainInfo       客户主数据
     */
    public void addressFix(CustomerMainInfo mainInfo) {
        String uid = mainInfo.getUid();
        UserApplyInfo applyInfo = getUserApplyInfo(uid);
        List<UserApplyChannelInfo> applyChannelInfos = getUserApplyChannelInfos(uid);
        Map<String, List<CustomerAddressInfo>> addressInfoMap = new HashMap<>();
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, null);
        if (CollectionUtils.isNotEmpty(addressInfos)) {
            addressInfoMap = addressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        }
        if (StringUtils.isNotBlank(applyInfo.getAddress()) || StringUtils.isNotBlank(applyInfo.getCity())
                || StringUtils.isNotBlank(applyInfo.getProvince()) || StringUtils.isNotBlank(applyInfo.getCountryTown())
                || StringUtils.isNotBlank(applyInfo.getParallel()) || StringUtils.isNotBlank(applyInfo.getMeridian())) {
            CustomerAddressInfo addressInfo = applyAddressBuild(applyInfo, applyChannelInfos, mainInfo, addressInfoMap);
            if (addressInfo.getId() == null) {
                customerAddressInfoRepo.save(addressInfo);
            }
            mainInfo.setApplyAddressId(addressInfo.getId());
        } else {
            mainInfo.setApplyAddressId(null);
        }
        if (StringUtils.isNotBlank(applyInfo.getResidentialAddress()) || StringUtils.isNotBlank(applyInfo.getResidentialDetailAddress())) {
            CustomerAddressInfo residenceAddress = residenceAddressBuild(applyInfo, applyChannelInfos, mainInfo, addressInfoMap);
            if (residenceAddress.getId() == null) {
                customerAddressInfoRepo.save(residenceAddress);
            }
            mainInfo.setResidenceAddressId(residenceAddress.getId());
        } else {
            mainInfo.setResidenceAddressId(null);
        }
    }

    /**
     * 构建进件地址信息
     *
     * @param applyInfo         进件信息
     * @param applyChannelInfos     进件渠道信息
     * @param mainInfo              主信息
     * @param addressInfoMap        地址列表
     * @return  进件地址信息
     */
    private CustomerAddressInfo applyAddressBuild(UserApplyInfo applyInfo,
                                                List<UserApplyChannelInfo> applyChannelInfos,
                                                CustomerMainInfo mainInfo, Map<String,
                                                List<CustomerAddressInfo>> addressInfoMap) {
        String customerNo = mainInfo.getCustomerNo();
        String address = applyInfo.getAddress();
        String uid = applyInfo.getUid();
        AtomicReference<String> channelAtomic = new AtomicReference<>(getChannel(applyInfo.getChannel()));
        // 进件地址
        String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
        if (CollectionUtils.isNotEmpty(applyChannelInfos)) {
            Optional<UserApplyChannelInfo> applyChannelInfo = applyChannelInfos.stream()
                    .filter(channelInfo -> StringUtils.equals(channelInfo.getAddress(), applyInfo.getAddress())
                            && StringUtils.equals(channelInfo.getCity(), applyInfo.getCity())
                            && StringUtils.equals(channelInfo.getProvince(), applyInfo.getProvince())
                            && StringUtils.equals(channelInfo.getCountryTown(), applyInfo.getCountryTown())
                            && StringUtils.equals(channelInfo.getParallel(), applyInfo.getParallel())
                            && StringUtils.equals(channelInfo.getMeridian(), applyInfo.getMeridian())).findFirst();
            applyChannelInfo.ifPresent(item -> channelAtomic.set(getChannel(item.getChannel())));
        }
        CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
                .customerNo(customerNo)
                .channel(channelAtomic.get())
                .uid(uid)
                .addressType(desc)
                .address(address)
                .city(applyInfo.getCity())
                .countryTown(applyInfo.getCountryTown())
                .province(applyInfo.getProvince())
                .latitude(applyInfo.getParallel())
                .longitude(applyInfo.getMeridian())
                .createdAt(applyInfo.getCreatedAt())
                .updatedAt(applyInfo.getUpdatedAt())
                .build();
        if (StringUtils.isBlank(applyInfo.getCity()) && StringUtils.isBlank(applyInfo.getProvince()) && StringUtils.isBlank(applyInfo.getCountryTown())) {
            parseAndSetAddresses(address, applyAddress);
        }
        if (addressInfoMap.containsKey(desc)) {
            for (CustomerAddressInfo addressInfo : addressInfoMap.get(desc)) {
                if (StringUtils.equals(addressInfo.getAddress(), applyAddress.getAddress())
                        && StringUtils.equals(addressInfo.getCity(), applyAddress.getCity())
                        && StringUtils.equals(addressInfo.getProvince(), applyAddress.getProvince())
                        && StringUtils.equals(addressInfo.getCountryTown(), applyAddress.getCountryTown())
                        && StringUtils.equals(addressInfo.getLatitude(), applyAddress.getLatitude())
                        && StringUtils.equals(addressInfo.getLongitude(), applyAddress.getLongitude())
                        && StringUtils.equals(addressInfo.getChannel(), channelAtomic.get())) {
                    return addressInfo;
                }
            }
        }
        return applyAddress;
    }


    private CustomerAddressInfo residenceAddressBuild(UserApplyInfo applyInfo,
                                                     List<UserApplyChannelInfo> applyChannelInfos,
                                                     CustomerMainInfo customerMainInfo,
                                                     Map<String, List<CustomerAddressInfo>> addressInfoMap) {
        String customerNo = customerMainInfo.getCustomerNo();
        String address = applyInfo.getResidentialDetailAddress();
        String uid = applyInfo.getUid();
        AtomicReference<String> channelAtomic = new AtomicReference<>(getChannel(applyInfo.getChannel()));
        // 进件地址
        String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
        if (CollectionUtils.isNotEmpty(applyChannelInfos)) {
            Optional<UserApplyChannelInfo> applyChannelInfo = applyChannelInfos.stream()
                    .filter(channelInfo -> StringUtils.equals(channelInfo.getResidentialDetailAddress(), address)
                            && StringUtils.equals(channelInfo.getResidentialAddress(), applyInfo.getResidentialAddress())).findFirst();
            applyChannelInfo.ifPresent(item -> channelAtomic.set(getChannel(item.getChannel())));
        }
        CustomerAddressInfo residenceAddress = CustomerAddressInfo.builder()
                .customerNo(customerNo)
                .channel(channelAtomic.get())
                .uid(uid)
                .addressType(desc)
                .address(StringUtils.replace(address, "/", ""))
                .createdAt(applyInfo.getCreatedAt())
                .updatedAt(applyInfo.getUpdatedAt())
                .build();
        if (StringUtils.isNotBlank(applyInfo.getResidentialAddress())) {
            parseAndSetAddresses(applyInfo.getResidentialAddress(), residenceAddress);
        }
        if (addressInfoMap.containsKey(desc)) {
            for (CustomerAddressInfo addressInfo : addressInfoMap.get(desc)) {
                if (StringUtils.equals(addressInfo.getAddress(), residenceAddress.getAddress())
                        && StringUtils.equals(addressInfo.getCity(), residenceAddress.getCity())
                        && StringUtils.equals(addressInfo.getProvince(), residenceAddress.getProvince())
                        && StringUtils.equals(addressInfo.getCountryTown(), residenceAddress.getCountryTown())
                        && StringUtils.equals(addressInfo.getChannel(), channelAtomic.get())) {
                    return addressInfo;
                }
            }
        }
        return residenceAddress;
    }

    private String getChannel(String channel) {
        channel = ChannelConvertAspect.channelConvert(channel, commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        return channel;
    }

    private List<UserApplyChannelInfo> getUserApplyChannelInfos(String uid) {
        Condition<UserApplyChannelInfo> condition2 = new Condition<>(UserApplyChannelInfo.class);
        condition2.and().andEqual(UserApplyChannelInfo::getUid, uid);
        return userApplyChannelInfoMapper.findAllByCondition(condition2);
    }

    private UserApplyInfo getUserApplyInfo(String uid) {
        Condition<UserApplyInfo> condition = new Condition<>(UserApplyInfo.class);
        condition.and().andEqual(UserApplyInfo::getUid, uid);
        return userApplyInfoMapper.findOne(condition);
    }
}
