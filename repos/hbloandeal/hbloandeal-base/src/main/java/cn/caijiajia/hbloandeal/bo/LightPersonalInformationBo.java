package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.lend.v3.AcademicInfo;
import cn.caijiajia.hbloandeal.lend.v3.CompanyInfo;
import cn.caijiajia.hbloandeal.lend.v3.IncomeInfo;
import cn.caijiajia.hbloandeal.lend.v3.MarriageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 轻资产个人信息
 *
 * @author sjh
 * @date 2022/3/30 8:08 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightPersonalInformationBo {
    @ApiModelProperty("收入")
    private IncomeInfo incomeInfo;
    @ApiModelProperty("婚姻")
    private MarriageInfo marriageInfo;
    @ApiModelProperty("公司")
    private CompanyInfo companyInfo;
    // 学历
    private AcademicInfo academicInfo;
}
