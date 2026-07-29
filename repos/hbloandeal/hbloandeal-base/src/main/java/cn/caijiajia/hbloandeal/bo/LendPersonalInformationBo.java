package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.lend.v3.AcademicInfo;
import cn.caijiajia.hbloandeal.lend.v3.CompanyInfo;
import cn.caijiajia.hbloandeal.lend.v3.IncomeInfo;
import cn.caijiajia.hbloandeal.lend.v3.MarriageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPersonalInformationBo {

    @ApiModelProperty("根据资方获取补件项")
    Map<String,PersonalInformationItem> personalInformationItemMap;

    @ApiModelProperty("婚姻配置信息")
    private MarriageInfo marriageInfo;

    @ApiModelProperty("收入配置信息")
    private IncomeInfo incomeInfo;

    @ApiModelProperty("公司配置信息")
    private CompanyInfo companyInfo;

    @ApiModelProperty("职业配置信息")
    List<UserOccupationBo> userOccupationBoList;

    @ApiModelProperty("学历配置信息")
    private AcademicInfo academicInfo;
}
