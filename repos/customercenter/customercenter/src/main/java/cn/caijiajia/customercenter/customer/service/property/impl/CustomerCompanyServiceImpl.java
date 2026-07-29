package cn.caijiajia.customercenter.customer.service.property.impl;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerCompanyDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerCompanyInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerCompanyInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 客户公司数据处理类
 *
 * @author 黄士民
 * @date 2024/5/18 15:32
 */
@Service
public class CustomerCompanyServiceImpl implements ICustomerPropertyInfoService {

    @Resource
    private CustomerCompanyInfoRepo customerCompanyInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Override
    public void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (CollectionUtils.isEmpty(customerPropertyInfoReq.getCustomerCompanyInfoList())) {
            LogUtil.info("客户公司数据为空", getProperty().name(), customerPropertyInfoReq);
            return;
        }
        LogUtil.info("开始保存客户公司数据", getProperty().name(), customerPropertyInfoReq.getCustomerCompanyInfoList());
        // 执行保存逻辑
        saveCompanyInfo(customerPropertyInfoReq);
    }

    @Override
    public void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto) {
        List<CustomerCompanyDto> customerCompanyDtos = queryCompanyInfo(uid, customerNo, channel);
        customerPropertyDto.setCustomerCompanyDtos(customerCompanyDtos);
    }

    /**
     * 公司信息始终为新增逻辑，无更新逻辑
     *
     * @param customerPropertyInfoReq 公司资产信息bo
     */
    private void saveCompanyInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();
        // todo 这边是否要保证公司的唯一性，而不是直接新增数据，需等产品需求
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

        // 异步添加变更记录
        snapshotService.setAfterCompanyInfo(customerCompanyInfos);
        snapshotService.asyncChangeLog(customerPropertyInfoReq, ActionEnum.CUSTOMER_COMPANY);
    }

    /**
     * 获取客户名下公司信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回公司信息
     */
    private List<CustomerCompanyDto> queryCompanyInfo(String uid, String customerNo, String channel) {
        List<CustomerCompanyInfo> customerCompanyInfos = customerCompanyInfoRepo.queryCompanyInfoByUidCustomerNoChannel(uid, customerNo, channel);
        List<CustomerCompanyDto> customerCompanyInfoBos = new ArrayList<>();

        Optional.ofNullable(customerCompanyInfos).ifPresent(company -> company.forEach(info -> {
            CustomerCompanyDto customerCompanyDto = convertToCompanyInfoBo(info);
            customerCompanyInfoBos.add(customerCompanyDto);
        }));

        // 总是返回一个列表，避免返回null
        return customerCompanyInfoBos;
    }

    /**
     * 转换为CustomerCompanyInfoBo.CompanyInfo对象
     *
     * @param info  公司属性
     * @return 公司属性
     */
    private CustomerCompanyDto convertToCompanyInfoBo(CustomerCompanyInfo info) {
        CustomerCompanyDto customerCompanyInfoBo = new CustomerCompanyDto();
        BeanUtils.copyProperties(info, customerCompanyInfoBo);
        return customerCompanyInfoBo;
    }


    @Override
    public PropertyEnum getProperty() {
        return PropertyEnum.COMPANY;
    }
}
