package cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 360数科智信授信审核链接请求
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
public class SkzxQueryCreditLinkRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -8854576874345823964L;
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
     * 产品编码
     */
    @NotBlank(message = "产品编码不能为空")
    private String productCode;
    /**
     * 手机号
     * 用户注册手机号掩码
     */
    @NotBlank(message = "手机号不能为空")
    private String mobileMask;
    /**
     * 姓名
     * 用户姓名掩码
     */
    @NotBlank(message = "姓名不能为空")
    private String nameMask;
    /**
     * 身份证号
     * 用户身份证号码掩码
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCardNoMask;
    /**
     * 用户信息
     */
    private UserInfoSync userInfo;
    /**
     * 单位信息
     */
    private CompanyInfoSync companyInfo;

}
