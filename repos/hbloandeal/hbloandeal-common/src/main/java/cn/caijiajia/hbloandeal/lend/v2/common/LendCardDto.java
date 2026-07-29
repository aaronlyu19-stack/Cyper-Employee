package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * LendCardDto - 借款卡信息；
 *
 * @author: huang_jiangling
 * @date: 2019/11/22
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCardDto {

    @ApiModelProperty("标题")
    private String lendCardKey;

    @ApiModelProperty("公告")
    private String lendCardNotice;

    @ApiModelProperty("默认借款卡信息")
    private CardInfoResp.DefaultCardInfo lendCardInfo;

    @ApiModelProperty("信用卡列表")
    private List<CardInfoResp.CardInfo> lendCardList;

    @ApiModelProperty("借款卡作为还款卡")
    private boolean useLendCardAsRepayCard;

    @ApiModelProperty("一键绑卡引导文案")
    private String oneKeyBindGuideText;

    @ApiModelProperty("添加卡自动跳转")
    private Boolean addCardAutoJump = false;
}
