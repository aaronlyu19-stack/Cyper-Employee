package cn.caijiajia.accountingoperation.common.resp.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("分期标签结果")
public class LoanTagBatchDetailResp {
    private String stageOrderNo;
    private String stagePlanNo;
    private TagTypeEnum tagType;
    private Date tagTime;
    private String tagContent;
    private TagStatusEnum status;
    private String message;
}
