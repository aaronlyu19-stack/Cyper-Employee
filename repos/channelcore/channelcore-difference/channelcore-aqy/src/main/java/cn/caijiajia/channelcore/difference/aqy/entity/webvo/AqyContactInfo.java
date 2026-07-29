package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 联系人信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyContactInfo extends RestFulRequestBody {

    private static final long serialVersionUID = -8530544114030515136L;

    /**
     * 联系人1姓名
     */
    @NotBlank(message = "联系人1姓名不能为空")
    private String closeName;
    /**
     * 联系人1手机号
     */
    @NotBlank(message = "联系人1手机号不能为空")
    private String closeMobile;
    /**
     * 联系人1关系
     */
    private String closeRelationship;
    /**
     * 联系人2姓名
     */
    @NotBlank(message = "联系人2姓名不能为空")
    private String commonName;
    /**
     * 联系人2手机号
     */
    @NotBlank(message = "联系人2手机号不能为空")
    private String commonMobile;
    /**
     * 联系人2关系
     */
    private String commonRelationship;
    /**
     * 通讯录个数
     */
    private Integer contactCnt;
}
