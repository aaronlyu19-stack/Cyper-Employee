package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import cn.caijiajia.channelcore.difference.skzx.constants.credit.Education;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.Marriage;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.Nature;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信用户信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxUserInfo implements Serializable {

    private static final long serialVersionUID = 5880126860379249053L;
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;
    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
    /**
     * 婚姻状况
     * @see Marriage
     */
    @NotBlank(message = "婚姻状况不能为空")
    private String marriage;
    /**
     * 收入级别
     */
    private String monthlyIncome;
    /**
     * 受教育程度
     * @see Education
     */
    private String education;
    /**
     * 学校
     */
    private String school;
    /**
     * 职业
     * @see Nature
     */
    private String job;
    /**
     * 省份代码
     */
    private String province;
    /**
     * 城市代码
     */
    private String city;
    /**
     * 区代码
     */
    private String district;
    /**
     * 工作单位
     */
    private String workUnit;
    /**
     * 工作地址
     */
    private String workAddr;
    /**
     * 详细地址
     */
    private String addrDetail;


}
