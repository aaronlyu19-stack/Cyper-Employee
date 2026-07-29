package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "问卷")
public class LendQuestion {

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "答案")
    private String answers;

    private String length;

    private String prompt;
    private String type;
    private String key;
    private String column;
}
