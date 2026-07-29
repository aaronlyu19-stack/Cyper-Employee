package cn.caijiajia.customercenter.customer.bo;

import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * 客户公用信息的base类
 *
 * @author 黄士民
 * @date 2024/5/11 14:20
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInfoBaseBo {

    /**
     * 用户uid
     */
    @NotNull(message = "用户uid不能为空")
    @NotEmpty(message = "用户uid不能为空")
    protected String uid;

    /**
     * 客户ID
     */
    protected String customerNo;

    /**
     * 渠道信息
     */
    protected String channel;

    /**
     * 用户身份证
     */
    protected String certificateNo;

    /**
     * 用户手机号
     */
    protected String mobile;

    /**
     * 用户姓名
     */
    protected String name;

    @Builder(builderMethodName = "customerInfoBaseBoBuilder")
    public CustomerInfoBaseBo(String uid, String customerNo, String mobile, String name) {
        this.uid = uid;
        this.customerNo = customerNo;
        this.mobile = mobile;
        this.name = name;
    }
}
