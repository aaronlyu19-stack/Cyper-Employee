package cn.caijiajia.customeroperation.common.resp.view;

import cn.caijiajia.customercenter.base.resp.customer.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 功能: 基本信息视图响应
 *
 * @author 刘豪
 * @date 2025/12/4
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerMainInfoViewVo {


    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    @ApiModelProperty("职业描述")
    private String professionCode;

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 学历
     */
    @ApiModelProperty("学历")
    private String academic;

    /**
     * 公司
     */
    @ApiModelProperty("公司")
    private String workCompany;

    /**
     * 收入
     */
    @ApiModelProperty("收入")
    private String income;

    /**
     * 收入下限，单位元
     */
    @ApiModelProperty("收入下限，单位元")
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    @ApiModelProperty("收入上限，单位元")
    private Integer incomeUpperLimit;
    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;
    /**
     * 渠道给的地址
     */
    @ApiModelProperty("渠道给的地址")
    private String detailAddress;


    @ApiModelProperty("更新时间")
    private Date updatedAt;


}
