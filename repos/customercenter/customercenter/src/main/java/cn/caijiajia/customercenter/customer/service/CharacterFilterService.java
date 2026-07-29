package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 客户信息过滤服务
 *
 * @author 付晓飞
 * @date 2024/9/2 下午5:11
 */
@Component
public class CharacterFilterService {

    @Resource
    private CustomerConfigs configs;

    /**
     * 过滤客户申请信息
     *
     * @param infoDto 客户申请信息
     */
    public void filterCustomerInfo(CustomerInfoDto infoDto) {
        if (infoDto != null) {
            CustomerMainDto customerMainDto = infoDto.getCustomerMainDto();
            if (null != customerMainDto) {
                filterMainDto(customerMainDto);
            }
            List<CustomerAddressDto> customerAddressDtoList = infoDto.getCustomerAddressDtoList();
            if (!CollectionUtils.isEmpty(customerAddressDtoList)) {
                customerAddressDtoList.stream()
                        .filter(x -> !StringUtils.equals(x.getAddressType(), CustomerAddressType.RESIDENCE_ADDRESS.getDesc()))
                        .forEach(this::filterUserAddressInfo);
            }
            List<CustomerContactDto> customerContactDtoList = infoDto.getCustomerContactDtoList();
            if (!CollectionUtils.isEmpty(customerContactDtoList)) {
                customerContactDtoList.forEach(this::filterUserContactInfo);
            }
        }
    }

    /**
     * 过滤客户主要信息
     *
     * @param customerMainDto 客户主要信息
     */
    public void filterMainDto(CustomerMainDto customerMainDto) {
        customerMainDto.setNameFiltered(this.filter(customerMainDto.getName(), "name"));
        // 设置原始数据
        customerMainDto.setOriginalWorkCompanyName(customerMainDto.getWorkCompanyName());
        customerMainDto.setWorkCompanyName(this.filter(customerMainDto.getWorkCompanyName(), "name"));
        // 设置原始数据
        customerMainDto.setOriginalIdentificationAddress(customerMainDto.getIdentificationAddress());
        customerMainDto.setIdentificationAddress(this.filter(customerMainDto.getIdentificationAddress(), "address"));
        if (customerMainDto.getApplyAddress() != null) {
            customerMainDto.getApplyAddress().setAddress(this.filter(customerMainDto.getApplyAddress().getAddress(), "address"));
        }
    }

    /**
     * 过滤客户联系人信息
     *
     * @param contactInfo 客户联系人信息
     */
    public void filterUserContactInfo(CustomerContactDto contactInfo) {
        if (null != contactInfo) {
            contactInfo.setContactName(this.filter(contactInfo.getContactName(), "name"));
        }
    }

    /**
     * 过滤地址信息
     *
     * @param customerAddressDto 客户地址信息
     */
    public void filterUserAddressInfo(CustomerAddressDto customerAddressDto) {
        if (null != customerAddressDto) {
            customerAddressDto.setAddress(this.filter(customerAddressDto.getAddress(), "address"));
        }
    }

    /**
     * 过滤客户申请信息
     *
     * @param info 客户申请信息
     * @param type 类型
     * @return 过滤后的信息
     */
    public String filter(String info, String type) {
        Map<String, List<String>> codePointList = configs.getCodePointList();
        if (StringUtils.isBlank(info)
                || CollectionUtils.isEmpty(codePointList)
                || CollectionUtils.isEmpty(codePointList.get(type))) {
            return info;
        }
        StringBuilder sb = new StringBuilder();
        for (int index = 0; index < info.length(); index++) {
            if (isNoneEmojiCharacter(info.charAt(index), codePointList.get(type))) {
                sb.append(info.charAt(index));
            }
        }
        String outInfo = sb.toString();
        if (StringUtils.isNotBlank(outInfo)) {
            return outInfo;
        } else {
            return "未知";
        }
    }

    /**
     * 判断是否为非表情字符
     *
     * @param character 字符
     * @param list      字符集合
     * @return true：非表情字符，false：表情字符
     */
    private boolean isNoneEmojiCharacter(char character, List<String> list) {
        String toHexString = Integer.toHexString(character);
        int codePoint = Integer.parseInt(toHexString, 16);
        for (String code : list) {
            String[] split = code.split(",");
            if (split.length == 1 && Integer.parseInt(split[0], 16) == codePoint) {
                return true;
            } else if (split.length == 2
                    && (codePoint >= Integer.parseInt(split[0], 16)) && codePoint <= Integer.parseInt(split[1], 16)) {
                return true;
            }
        }
        return false;
    }

}