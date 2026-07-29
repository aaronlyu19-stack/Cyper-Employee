package cn.caijiajia.hbloandeal.bo;


import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalInformationItem {

    @ApiModelProperty("是否需要展示婚姻项")
    private boolean marriage;

    @ApiModelProperty("是否需要展示收入项")
    private boolean income;

    @ApiModelProperty("是否需要展示公司项")
    private boolean company;

    @ApiModelProperty("是否需要展示职业项")
    private boolean userProfession;

    @ApiModelProperty("是否需要展示学历项")
    private boolean academic;
}
