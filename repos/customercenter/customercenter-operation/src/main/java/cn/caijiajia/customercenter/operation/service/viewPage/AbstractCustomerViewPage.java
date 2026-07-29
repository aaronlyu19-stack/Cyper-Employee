package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import lombok.extern.slf4j.Slf4j;

/**
 * 功能描述:客户信息视图页面抽象基类
 * 提供通用的工具方法,减少重复代码
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
public abstract class AbstractCustomerViewPage implements ICustomerViewPage {

    /**
     * 验证客户信息是否为空
     *
     * @param customerInfoDto 客户信息DTO
     * @return true-数据有效, false-数据无效
     */
    protected boolean isValidCustomerInfo(CustomerInfoDto customerInfoDto) {
        return customerInfoDto != null && customerInfoDto.getCustomerMainDto() != null;
    }

    /**
     * 验证客户基本信息是否为空(仅检查 customerInfoDto)
     *
     * @param customerInfoDto 客户信息DTO
     * @return true-数据有效, false-数据无效
     */
    protected boolean isValidBasicInfo(CustomerInfoDto customerInfoDto) {
        return customerInfoDto != null;
    }

    /**
     * 将布尔值转换为中文描述
     *
     * @param value 布尔值
     * @return "是" 或 "否"
     */
    protected String booleanToChinese(Boolean value) {
        return Boolean.TRUE.equals(value) ? "是" : "否";
    }

    /**
     * 获取字符串值,为空时返回默认描述
     *
     * @param value        原始值
     * @param defaultValue 默认值
     * @return 处理后的值
     */
    protected String getOrDefault(String value, String defaultValue) {
        return value != null ? value : defaultValue;
    }
}
