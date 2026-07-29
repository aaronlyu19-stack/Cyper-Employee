package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * RepayCardDto - 还款卡信息；
 *
 * @author: huang_jiangling
 * @date: 2019/11/22
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCardDto {

    @ApiModelProperty("标题")
    private String repayCardKey;

    @ApiModelProperty("公告")
    private String repayCardNotice;

    @ApiModelProperty("默认还款卡信息")
    private CardInfoResp.DefaultCardInfo repayCardInfo;

    @ApiModelProperty("储蓄卡列表")
    private List<CardInfoResp.CardInfo> repayCardList;

    @ApiModelProperty("借款卡作为还款卡")
    private Boolean useLendCardAsRepayCard;

    @ApiModelProperty("一键绑卡引导文案")
    private String oneKeyBindGuideText;

    @ApiModelProperty("添加卡自动跳转")
    private Boolean addCardAutoJump = false;
}
