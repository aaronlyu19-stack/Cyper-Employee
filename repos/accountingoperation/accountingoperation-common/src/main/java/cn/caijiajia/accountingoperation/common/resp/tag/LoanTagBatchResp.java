package cn.caijiajia.accountingoperation.common.resp.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:46
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("标签批次结果")
public class LoanTagBatchResp {
    private String batchNo;
    private Date batchTime;
    private TagGroupEnum tagGroup;
    private List<LoanTagBatchDetailResp> detailResps;
}
