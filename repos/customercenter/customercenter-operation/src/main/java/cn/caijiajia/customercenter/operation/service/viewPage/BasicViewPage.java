package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.enums.IncomeEnum;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;
import cn.caijiajia.customercenter.customer.service.impl.CustomerChannelServiceImpl;
import cn.caijiajia.customercenter.customer.service.impl.CustomerEducationServiceImpl;
import cn.caijiajia.customercenter.customer.service.impl.CustomerWorkServiceImpl;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.ViewTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.view.CustomerMainInfoViewVo;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 功能描述:基本信息视图页面
 * 展示客户的九要素基本信息
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
@Component
public class BasicViewPage extends AbstractCustomerViewPage {

    @Resource
    private CustomerChannelServiceImpl customerChannelService;

    @Resource
    private CustomerEducationServiceImpl customerEducationService;

    @Resource
    private CustomerWorkServiceImpl customerWorkInfoService;

    @Override
    public void buildViewData(CustomerMainInfoViewResp viewInfo, CustomerInfoDto customerInfoDto) {
        if (!isValidCustomerInfo(customerInfoDto)) {
            return;
        }

        CustomerMainDto customerMainDto = customerInfoDto.getCustomerMainDto();

        // 设置客户主要信息
        setCustomerMainInfo(viewInfo, customerMainDto);

        // 构建渠道视图信息
        buildChannelViewInfo(viewInfo, customerInfoDto.getUid());

    }

    /**
     * 设置客户主要信息
     *
     * @param viewInfo        视图响应对象
     * @param customerMainDto 客户主数据
     */
    private void setCustomerMainInfo(CustomerMainInfoViewResp viewInfo, CustomerMainDto customerMainDto) {
        viewInfo.setProfessionCode(customerMainDto.getProfessionCode());
        viewInfo.setAcademic(customerMainDto.getHighestAcademic());
        viewInfo.setMarriage(customerMainDto.getMarriage());
        viewInfo.setResidenceStatus(customerMainDto.getResidenceStatus());
        viewInfo.setLatestDetailAddress(DataMaskUtils.maskAddress(customerMainDto.getLatestDetailAddress()));
        viewInfo.setIdentificationAddress(DataMaskUtils.maskAddress(customerMainDto.getIdentificationAddress()));
        viewInfo.setResidenceAddress(DataMaskUtils.maskAddress(buildResidenceAddress(customerMainDto.getResidenceAddress())));
        viewInfo.setMobile(DataMaskUtils.maskPhone(customerMainDto.getLatestMobile()));
        viewInfo.setEmail(DataMaskUtils.maskEmail(customerMainDto.getEmail()));
        viewInfo.setIncome(IncomeEnum.getDescByIncomeRange(customerMainDto.getIncomeLowerLimit(), customerMainDto.getIncomeUpperLimit()));
        viewInfo.setIncomeLowerLimit(customerMainDto.getIncomeLowerLimit());
        viewInfo.setIncomeUpperLimit(customerMainDto.getIncomeUpperLimit());
        viewInfo.setWorkCompany(DataMaskUtils.maskCompany(customerMainDto.getWorkCompanyName()));
    }

    /**
     * 构建居住地址
     *
     * @param customerAddressDto 居住地址信息
     * @return 居住地址
     */
    private String buildResidenceAddress(CustomerAddressDto customerAddressDto) {
       if(customerAddressDto == null) {
           return null;
       }
       if(StringUtils.isNotBlank(customerAddressDto.getAddress())) {
           return customerAddressDto.getAddress();
       }
       return null;
    }

    /**
     * 构建渠道视图信息
     *
     * @param viewInfo 视图响应对象
     * @param uid      客户UID
     */
    private void buildChannelViewInfo(CustomerMainInfoViewResp viewInfo, String uid) {
        List<CustomerChannelInfo> channels = customerChannelService.channelInfoList(uid);
        if (channels == null || channels.isEmpty()) {
            return;
        }

        List<CustomerEducationInfo> educations = customerEducationService.findCustomerEducation(uid, null);
        List<CustomerWorkInfo> works = customerWorkInfoService.findWorkInfo(uid, null, true);

        // 使用 Map 优化性能,避免每次循环都遍历整个列表
        Map<String, String> educationMap = buildEducationMap(educations);
        Map<String, String> workCompanyMap = buildWorkCompanyMap(works);

        List<CustomerMainInfoViewVo> customerMainInfoViewVoList = new ArrayList<>();
        for (CustomerChannelInfo channel : channels) {
            CustomerMainInfoViewVo viewVo = buildChannelViewVo(channel, educationMap, workCompanyMap);
            customerMainInfoViewVoList.add(viewVo);
        }

        viewInfo.setChannelInfo(customerMainInfoViewVoList);
    }

    /**
     * 构建教育信息映射 (渠道 -> 学历)
     *
     * @param educations 教育信息列表
     * @return 渠道到学历的映射
     */
    private Map<String, String> buildEducationMap(List<CustomerEducationInfo> educations) {
        if (educations == null || educations.isEmpty()) {
            return new HashMap<>();
        }
        return educations.stream()
                .collect(Collectors.toMap(
                        CustomerEducationInfo::getChannel,
                        CustomerEducationInfo::getAcademic,
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 构建工作信息映射 (渠道 -> 公司名称)
     *
     * @param works 工作信息列表
     * @return 渠道到公司名称的映射
     */
    private Map<String, String> buildWorkCompanyMap(List<CustomerWorkInfo> works) {
        if (works == null || works.isEmpty()) {
            return new HashMap<>();
        }
        return works.stream()
                .filter(work -> work.getWorkCompanyName() != null && work.getChannel() != null) // 过滤掉null对象和null key
                .collect(Collectors.toMap(
                        CustomerWorkInfo::getChannel,
                        CustomerWorkInfo::getWorkCompanyName,
                        (existing, replacement) -> existing, // 当存在重复key时，保留第一个值
                        HashMap::new // 明确指定Map实现类
                ));
    }


    /**
     * 构建单个渠道的视图对象
     *
     * @param channel        渠道信息
     * @param educationMap   教育信息映射
     * @param workCompanyMap 工作信息映射
     * @return 渠道视图对象
     */
    private CustomerMainInfoViewVo buildChannelViewVo(CustomerChannelInfo channel,
                                                      Map<String, String> educationMap,
                                                      Map<String, String> workCompanyMap) {
        CustomerMainInfoViewVo viewVo = BeanUtil.copyProperties(channel, CustomerMainInfoViewVo.class);

        // 设置学历
        viewVo.setAcademic(educationMap.get(channel.getChannel()));

        // 设置详细地址(脱敏)
        viewVo.setDetailAddress(DataMaskUtils.maskAddress(channel.getDetailAddress()));

        viewVo.setIncome(IncomeEnum.getDescByIncomeRange(channel.getIncomeLowerLimit(), channel.getIncomeUpperLimit()));
        // 设置邮箱(脱敏)
        viewVo.setEmail(DataMaskUtils.maskEmail(channel.getEmail()));

        // 设置工作公司(脱敏)
        String workCompany = workCompanyMap.get(channel.getChannel());
        viewVo.setWorkCompany(DataMaskUtils.maskCompany(workCompany));

        return viewVo;
    }

    @Override
    public String getViewType() {
        return ViewTypeEnum.BASIC.getCode();
    }

}
