package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <pre>
 * 苏宁银行线下还款查询响应
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
public class SuningQueryAllResp {

    private Integer currentPage;

    private Integer pageSize;

    private Long total;

    List<SuningQueryResp> suningQueryResps;

}
