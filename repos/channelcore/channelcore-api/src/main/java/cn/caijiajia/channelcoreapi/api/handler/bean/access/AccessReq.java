package cn.caijiajia.channelcoreapi.api.handler.bean.access;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @author 黄士民
 * @date 2024/12/27 11:15
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccessReq extends BaseReq {

    private static final long serialVersionUID = 3699351953742310972L;
    /**
     * 渠道撞库流水号
     */
    @NotBlank(message = "撞库流水号不能为空")
    private String channelAccessSerial;
    /**
     * 手机号md5
     **/
    private String mobileMd5;
    /**
     * 身份证md5
     **/
    private String idNoMd5;
    /**
     * 姓名+身份证md5
     */
    private String nameIdNoMd5;
    /**
     * 姓名
     **/
    private String name;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 身份证号
     **/
    private String idNo;

    /**
     * 扩展信息
     */
    private AccessExtFactsReq accessExtFactsReq;

    /**
     * 渠道撞库时间，毫秒时间戳
     */
    private Long channelAccessTime;

    /**
     * 通过授信记录判断是否为借款准入
     */
    private Indicator judgeLendSceneByCredit;
}
