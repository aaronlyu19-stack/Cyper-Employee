package cn.caijiajia.accountingoperation.common.resp.remittance;

import cn.caijiajia.accountingoperation.common.bo.RemittanceTaskInfoBo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/27
 * time 上午10:47
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇任务单据响应参数")
public class TaskInfoResp {
    List<RemittanceTaskInfoBo> remittanceTaskInfoBoList;

    /**
     * 本金总金额
     */
    private Integer principalAmount;

    /**
     * 冲销总金额
     */
    private Integer reverseAmount;

    /**
     * 总共条数
     */
    private Integer totalSize;

}
