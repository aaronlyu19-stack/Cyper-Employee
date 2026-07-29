package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import cn.caijiajia.channelcore.difference.skzx.constants.credit.Education;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.Marriage;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.Nature;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * H5审核信息提交请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/14
 */
@Setter
@Getter
public class SkzxH5CreditInfo implements Serializable {

    private static final long serialVersionUID = 8290363009700364145L;
    /**
     * 用户
     */
    @NotBlank(message = "用户不能为空")
    private String userId;
    /**
     * 申请单号
     */
    @NotBlank(message = "申请单号不能为空")
    private String creditApplyNo;
    /**
     * 婚姻状况
     * @see Marriage
     */
    @NotBlank(message = "婚姻状况不能为空")
    private String marriage;
    /**
     * 受教育程度
     * @see Education
     */
    @NotBlank(message = "婚姻状况不能为空")
    private String education;
    /**
     * 职业信息
     * @see Nature
     */
    @NotBlank(message = "职业信息不能为空")
    private String job;
    /**
     * 省份代码
     */
    @NotBlank(message = "省份代码不能为空")
    private String province;
    /**
     * 城市代码
     */
    @NotBlank(message = "城市代码不能为空")
    private String city;
    /**
     * 区代码
     */
    @NotBlank(message = "区代码不能为空")
    private String district;
    /**
     * 详细地址
     */
    @NotBlank(message = "详细地址不能为空")
    private String addrDetail;
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    private String companyName;
}
