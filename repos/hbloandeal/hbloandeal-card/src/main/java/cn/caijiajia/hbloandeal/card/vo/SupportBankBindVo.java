package cn.caijiajia.hbloandeal.card.vo;

import cn.caijiajia.hbloandeal.bo.PopupBoxBo;
import cn.caijiajia.hbloandeal.card.bo.Permission;
import cn.caijiajia.hbloandeal.card.bo.SupplierConfig;
import cn.caijiajia.hbloandeal.card.bo.SupportBankBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 功能描述：绑卡页面展示信息
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/27 5:38 下午
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportBankBindVo {


    @ApiModelProperty("未收到验证码提示内容")
    private String notReceived;

    @ApiModelProperty("银行名称")
    private List<SupportBankBo> banks;

    @ApiModelProperty("绑卡页头部话术")
    private String bindCardHeadText;

    @ApiModelProperty("协议相关信息")
    private Object contract;

    @ApiModelProperty("相机权限许可")
    private Permission permission;

    @ApiModelProperty("供应商配置")
    private SupplierConfig supplierConfig;

    @ApiModelProperty("账户类型:轻/重")
    private String accountType;

    @ApiModelProperty("绑一类卡提示弹窗")
    private PopupBoxBo popupBox;

}
