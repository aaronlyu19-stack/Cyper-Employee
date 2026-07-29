package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 学历信息
 *
 * @author gyk
 * @date 2024/11/25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicInfo {

    @ApiModelProperty("公告")
    private String academicNotice;

    @ApiModelProperty("底部文案")
    private String academicDesc;

    @ApiModelProperty("标题")
    private String academicKey;

    @ApiModelProperty("列表")
    private List<PersonalItemKey> academicList;
}
