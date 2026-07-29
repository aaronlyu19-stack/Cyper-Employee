package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.common.bo.LendUseTypeBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * LendPurposeDto - 借款用途对象；
 *
 * @author: huang_jiangling
 * @date: 2019/11/22
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPurposeDto {

    @ApiModelProperty("标题")
    private String lendUseTypeKey;

    @ApiModelProperty("公告")
    private String lendUseTypeNotice;

    @ApiModelProperty("借款用途列表")
    private List<LendUseTypeBo> lendUseTypeBoList;

    @ApiModelProperty("借款用途描述")
    private String lendUseDesc;

    @ApiModelProperty("描述位置")
    private String descPosition;

    @ApiModelProperty("是否双列展示")
    private boolean doubleColumnTag;
}
