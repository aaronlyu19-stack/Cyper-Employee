package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.ValidationGroups;
import cn.caijiajia.channelcoreapi.constants.credit.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * <pre>
 * 用户基本信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class UserBaseInfo implements Serializable {

    private static final long serialVersionUID = 3927179541429441262L;
    /**
     * 客户姓名
     */
    @NotBlank(message = "客户姓名不能为空")
    @Size(min = 2, max = 60, message = "客户姓名长度不正确")
    private String name;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    @Size(min = 18, max = 18, message = "身份证号长度不正确")
    @Pattern(regexp = "^[1-9]\\d{5}(19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", message = "身份证号格式不正确")
    private String identificationNo;
    /**
     * 手机号码
     */
    @NotBlank(message = "手机号码不能为空")
    @Pattern(regexp = "^(0|86|17951)?(13[0-9]|15[012356789]|16[67]|17[0-9]|18[0-9]|14[57]|19[0-9])[0-9]{8}$", message = "手机号码格式不正确")
    private String mobile;
    /**
     * 用户学历
     */
    private Education education;
    /**
     * 婚姻状况
     */
    private Marriage marriage;
    /**
     * 性别
     */
    private Gender gender;
    /**
     * 邮箱
     * 请满足如下正则^\s*\w+(?:\.{0,1}[\w-]+)*@[a-zA-Z0-9]+(?:[-.][a-zA-Z0-9]+)*\.[a-zA-Z]+\s*$
     */
    @Pattern(regexp = "^\\s*\\w+(?:\\.{0,1}[\\w-]+)*@[a-zA-Z0-9]+(?:[-.][a-zA-Z0-9]+)*\\.[a-zA-Z]+\\s*$", message = "邮箱格式不正确", groups = ValidationGroups.Email.class)
    private String email;
    /**
     * 生日
     */
    private String birthDay;
    /**
     * 居住地房产情况
     * 自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    private ResidenceType residenceType;
    /**
     * 现居住地年限
     */
    private String residenceDuration;
    /**
     * 家庭住址
     */
    private String residenceAddress;
    /**
     * 工作类型
     */
    private WorkType workType;
    /**
     * 职业-new
     */
    private Profession profession;
    /**
     * 平均月收入
     */
    private MonthlyIncomeLever monthlyIncome;
    /**
     * 公司名称
     */
    private String companyName;
    /**
     * 公司所在省
     */
    private String provinceForCompany;
    /**
     * 公司所在市
     */
    private String cityForCompany;
    /**
     * 公司所在区
     */
    private String countryTownForCompany;
    /**
     * 公司电话
     */
    private String mobileForCompany;
    /**
     * 公司详细地址
     */
    private String companyAddress;
    /**
     * 毕业年限
     */
    private String graduationYears;
    /**
     * 现公司入职时间
     */
    private String entryDate;

}