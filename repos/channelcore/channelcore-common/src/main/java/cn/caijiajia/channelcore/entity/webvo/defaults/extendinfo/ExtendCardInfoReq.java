package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * <pre>
 * 银行卡信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
public class ExtendCardInfoReq extends RestFulRequestBody {

    private static final long serialVersionUID = 3181687179526569136L;
    /**
     * 银行卡卡号
     */
    @JSONField(name = "card_no")
    @ApiModelProperty("银行卡卡号")
    private String cardNo;
    /**
     * 银行卡银行预留手机号
     */
    @JSONField(name = "card_user_mobile")
    @ApiModelProperty("银行卡银行预留手机号")
    private String userMobile;
    /**
     * 银行卡用户姓名
     */
    @JSONField(name = "card_user_name")
    @ApiModelProperty("银行卡用户姓名")
    private String userName;
    /**
     * 银行卡用户身份证号
     */
    @JSONField(name = "card_id_number")
    @ApiModelProperty("银行卡用户身份证号")
    private String idNumber;
}
