package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 收入信息
 *
 * @author gyk
 * @date 2021/05/19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeInfo {

    @ApiModelProperty("公告")
    private String incomeNotice;

    @ApiModelProperty("底部文案")
    private String incomeDesc;

    @ApiModelProperty("标题")
    private String incomeKey;

    @ApiModelProperty("列表")
    private List<PersonalItemKey> incomeList;
}
