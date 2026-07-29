package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;

/**
 * 功能描述：客户信息视图页面接口
 * 定义统一的view构建规范，每种view类型都需要实现此接口
 *
 * @author 刘豪
 * @date 2024/12/01
 */
public interface ICustomerViewPage {

    /**
     * 构建视图数据
     *
     * @param customerInfoDto 客户信息DTO，包含客户的所有信息
     * @param customerMainInfoViewResp 客户主信息视图响应对象，用于构建视图数据
     * @return 返回标签数据列表，用于前端展示
     */
    void buildViewData(CustomerMainInfoViewResp customerMainInfoViewResp, CustomerInfoDto customerInfoDto);

    /**
     * 获取视图类型
     *
     * @return 返回视图类型枚举的code
     */
    String getViewType();


}
