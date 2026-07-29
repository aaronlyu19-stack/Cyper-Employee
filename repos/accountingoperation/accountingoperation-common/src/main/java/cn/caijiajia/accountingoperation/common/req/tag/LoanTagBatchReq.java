package cn.caijiajia.accountingoperation.common.req.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:41
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("标签批次")
public class LoanTagBatchReq {
    @NotBlank(message = "batchNo不能够为空")
    private String batchNo;
    @NotNull(message = "batchTime不能够为空")
    private Date batchTime;
    @NotNull(message = "tagGroup不能够为空")
    private TagGroupEnum tagGroup;
    @NotEmpty(message = "detailReqs不能够为空")
    private List<LoanTagBatchDetailReq> detailReqs;
}
