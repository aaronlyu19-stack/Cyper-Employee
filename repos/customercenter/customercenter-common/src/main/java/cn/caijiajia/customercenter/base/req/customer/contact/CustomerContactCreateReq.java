package cn.caijiajia.customercenter.base.req.customer.contact;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 客户联系人信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class CustomerContactCreateReq extends BaseReq {

    /**
     * 要更新的客户联系人列表
     */
    @ApiModelProperty("客户联系人")
    @NotEmpty(message = "联系人列表不能为空")
    private List<CustomerContactForm> contactList;

    @Builder
    public CustomerContactCreateReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                                    String reason, List<CustomerContactForm> contactList) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.contactList = contactList;
    }
}
