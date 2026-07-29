package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.ContractInfoBo;
import cn.caijiajia.hbloandeal.common.bo.LendLocationBo;
import cn.caijiajia.hbloandeal.contants.SignStatusEnum;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSignPaymentResp {

    // 签约公告
    private String signNotice;
    // 储蓄卡后四位
    private String shortCardNo;
    // 储蓄卡logo
    private String cardLogoUrl;
    // 签约提示话术
    private String signTip;
    // 顶部颜色
    private String topColor;
    // 底部颜色
    private String bottomColor;
    // 卡id
    private String cardId;
    // 银行名称
    private String bankName;
    // 协议签署状态
    private SignStatusEnum status;

    /**
     * 居住地信息
     */
    private LendLocationDto lendLocationDto;

    /**
     * 当前卡对应的手机号
     */
    private String mobile;

    @ApiModelProperty("协议相关信息")
    private ContractInfoBo contract;

}
