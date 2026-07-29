package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.constant.VcodeTemplate;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
public class SendVCodeReq {

    /**
     * 用户uid
     */
    @NotNull
    private String uid;
    /**
     * 短信模块
     */
    @NotNull
    private VcodeTemplate vcodeTemplate;
    /**
     * 短信类型
     */
    private String smsType;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
    /**
     * 还款卡ID
     */
    @NotNull
    private String cardId;
    /**
     * 借款来源
     */
    private String lendSource;

    /**
     * 下游绑卡时需要的扩展信息
     */
    private Map<String, Object> extend;
}
