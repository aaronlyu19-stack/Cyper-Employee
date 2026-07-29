package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 对公卡信息BO
 *
 * @author 付晓飞
 * @date 2022/10/25 4:41 下午
 */
@Deprecated
@ApiModel(value = "对公打款的卡信息")
@Data
public class CorporateCardInfoBo {

    /**
     * 收款账号
     */
    @ApiModelProperty(value = "收款账号")
    private String cardNo;

    /**
     * 收款人名称
     */
    @ApiModelProperty(value = "收款人名称")
    private String name;

    /**
     * 收款银行名称
     */
    @ApiModelProperty(value = "收款银行名称")
    private String payeeBankName;

    /**
     * 收款账户银行全称，如招商银行天山支行
     */
    @ApiModelProperty(value = "收款账户银行全称，如招商银行天山支行")
    private String payeeBankFullname;

    /**
     * 收款开户行省份
     */
    @ApiModelProperty(value = "收款开户行省份")
    private String crtpvc;

    /**
     * 收款开户行城市
     */
    @ApiModelProperty(value = "收款开户行城市")
    private String crtcty;

    /**
     * 数据有效校验
     * @return  有效 ：true 无效false
     */
    public boolean validateVerify() {
        return StringUtils.isNotBlank(cardNo) && StringUtils.isNotBlank(name) && StringUtils.isNotBlank(payeeBankName)
                && StringUtils.isNotBlank(payeeBankFullname) && StringUtils.isNotBlank(crtcty) && StringUtils.isNotBlank(crtcty);
    }

}
