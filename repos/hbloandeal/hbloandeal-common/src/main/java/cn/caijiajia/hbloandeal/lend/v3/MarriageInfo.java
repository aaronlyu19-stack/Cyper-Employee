package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 婚姻信息
 *
 * @author gyk
 * @date 2021/05/19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarriageInfo {

    @ApiModelProperty("公告")
    private String marriageNotice;

    @ApiModelProperty("底部文案")
    private String marriageDesc;

    @ApiModelProperty("标题")
    private String marriageKey;

    @ApiModelProperty("列表")
    private List<PersonalItemKey> marriageList;
}
