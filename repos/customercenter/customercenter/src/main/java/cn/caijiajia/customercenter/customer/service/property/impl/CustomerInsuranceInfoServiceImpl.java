package cn.caijiajia.customercenter.customer.service.property.impl;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerInsuranceDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerInsuranceInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerInsuranceInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.property.ICustomerPropertyInfoService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 客户保险处理类
 *
 * @author 黄士民
 * @date 2024/5/18 15:33
 */
@Service
public class CustomerInsuranceInfoServiceImpl implements ICustomerPropertyInfoService {

    @Resource
    private CustomerInsuranceInfoRepo customerInsuranceInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Override
    public void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq) {
        if (CollectionUtils.isEmpty(customerPropertyInfoReq.getCustomerInsuranceInfoList())) {
            LogUtil.info("客户保险数据为空", getProperty().name(), customerPropertyInfoReq);
            return;
        }
        LogUtil.info("开始保存客户保险数据", getProperty().name(), customerPropertyInfoReq.getCustomerInsuranceInfoList());
        saveCustomerInsuranceInfo(customerPropertyInfoReq);

    }

    @Override
    public void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto) {
        List<CustomerInsuranceDto> customerInsuranceDtos = queryCustomerInsuranceInfo(uid, customerNo,channel);
        customerPropertyDto.setCustomerInsuranceDtos(customerInsuranceDtos);

    }

    /**
     * 保存保险信息，保险始终为新增逻辑，无需判断是否需要更新
     *
     * @param customerPropertyInfoReq       客户资产信息
     */
    private void saveCustomerInsuranceInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        String uid = customerPropertyInfoReq.getUid();
        String customerNo = customerPropertyInfoReq.getCustomerNo();
        String channel = customerPropertyInfoReq.getChannel();

        List<CustomerInsuranceInfo> customerInsuranceInfos = new ArrayList<>();
        customerPropertyInfoReq.getCustomerInsuranceInfoList().forEach(insurance -> {
            CustomerInsuranceInfo customerInsuranceInfo = new CustomerInsuranceInfo();
            BeanUtils.copyProperties(insurance, customerInsuranceInfo);
            customerInsuranceInfo.setUid(uid);
            customerInsuranceInfo.setCustomerNo(customerNo);
            customerInsuranceInfo.setChannel(channel);
            customerInsuranceInfos.add(customerInsuranceInfo);
        });

        customerInsuranceInfoRepo.saveAllByHints(customerInsuranceInfos, null);

        // 异步添加变更记录
        snapshotService.setAfterInsuranceInfo(customerInsuranceInfos);
        snapshotService.asyncChangeLog(customerPropertyInfoReq, ActionEnum.CUSTOMER_INSURANCE_INFO);
    }

    /**
     * 查询保险信息
     *
     * @param uid        客户uid
     * @param customerNo    客户号
     * @return  保险信息
     */
    private List<CustomerInsuranceDto> queryCustomerInsuranceInfo(String uid, String customerNo, String channel) {
        List<CustomerInsuranceInfo> customerInsuranceInfo = customerInsuranceInfoRepo.queryInsuranceInfoByUidCustomerNoChannel(uid, customerNo, channel);
        List<CustomerInsuranceDto> customerInsuranceInfoBoList = new ArrayList<>();


        Optional.ofNullable(customerInsuranceInfo).ifPresent(insurance -> insurance.forEach(info -> customerInsuranceInfoBoList.add(convertToInsuranceInfoBo(info))));

        return customerInsuranceInfoBoList;
    }

    /**
     * 转换为CustomerInsuranceInfoBo.Insurance对象
     *
     * @param info      客户保险信息
     * @return      客户保险信息
     */
    private CustomerInsuranceDto convertToInsuranceInfoBo(CustomerInsuranceInfo info) {
        CustomerInsuranceDto insurance = new CustomerInsuranceDto();
        BeanUtils.copyProperties(info, insurance);
        return insurance;
    }

    @Override
    public PropertyEnum getProperty() {
        return PropertyEnum.INSURANCE;
    }
}
