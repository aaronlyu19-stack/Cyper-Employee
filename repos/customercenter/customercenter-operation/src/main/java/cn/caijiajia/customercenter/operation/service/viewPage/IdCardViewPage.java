package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.operation.convert.ViewDataConvert;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.ViewTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.view.CustomerIdCardViewVo;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 功能描述:身份证信息视图页面
 * 展示客户的身份证相关详细信息
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
@Component
public class IdCardViewPage extends AbstractCustomerViewPage {

    @Override
    public void buildViewData(CustomerMainInfoViewResp viewInfo, CustomerInfoDto customerInfoDto) {
        if (!isValidCustomerInfo(customerInfoDto)) {
            return;
        }

        CustomerMainDto customerMainDto = customerInfoDto.getCustomerMainDto();
        viewInfo.setIdCardInfo(buildIdCardViewVo(customerMainDto));

    }

    /**
     * 构建身份证视图对象
     *
     * @param customerMainDto 客户主数据
     * @return 身份证视图VO
     */
    private CustomerIdCardViewVo buildIdCardViewVo(CustomerMainDto customerMainDto) {
        return CustomerIdCardViewVo.builder()
                .name(customerMainDto.getName())
                .gender(customerMainDto.getGender())
                .certificateType(customerMainDto.getCertificateType())
                .certificateNo(DataMaskUtils.maskCertificateNo(customerMainDto.getCertificateNo()))
                .nation(customerMainDto.getNation())
                .identificationAddress(DataMaskUtils.maskAddress(customerMainDto.getIdentificationAddress()))
                .issueGroup(customerMainDto.getIssueGroup())
                .certificateValid(convertCertificateValid(customerMainDto))
                .build();
    }

    /**
     * 身份证有效期日期字符串转换
     *
     * @param customerMainDto 客户数据
     * @return 转换后的身份证有效期日期字符串
     */
    private String convertCertificateValid(CustomerMainDto customerMainDto) {
        Map<String, Object> customerMap = BeanUtil.beanToMap(customerMainDto);
        return ViewDataConvert.getMapStringFunction().apply(customerMap);
    }

    @Override
    public String getViewType() {
        return ViewTypeEnum.ID_CARD.getCode();
    }

}
