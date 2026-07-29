package cn.caijiajia.channelcoreapi.domain.credit;


import cn.caijiajia.channelcoreapi.constants.ValidationGroups;
import cn.caijiajia.channelcoreapi.constants.credit.Relation;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * <pre>
 * 联系人信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContactInfo implements Serializable {

    private static final long serialVersionUID = 4393220785539701252L;
    /**
     * 亲密联系人电话
     */
    @Pattern(regexp = "^(0|86|17951)?(13[0-9]|15[012356789]|16[67]|17[0-9]|18[0-9]|14[57]|19[0-9])[0-9]{8}$", message = "手机号码格式不正确", groups = {ValidationGroups.ContactMobile.class})
    private String closeMobile;
    /**
     * 亲密联系人姓名
     */
    @Size(min = 1, max = 60, message = "联系人姓名长度不正确")
    private String closeName;
    /**
     * 一般联系人电话
     */
    @Pattern(regexp = "^(0|86|17951)?(13[0-9]|15[012356789]|16[67]|17[0-9]|18[0-9]|14[57]|19[0-9])[0-9]{8}$", message = "手机号码格式不正确", groups = {ValidationGroups.ContactMobile.class})
    private String commonMobile;
    /**
     * 一般联系人姓名
     */
    @Size(min = 1, max = 60, message = "联系人姓名长度不正确")
    private String commonName;
    /**
     * 第一联系人关系
     */
    private Relation contactRelFst;
    /**
     * 第二联系人关系
     */
    private Relation contactRelSec;

}