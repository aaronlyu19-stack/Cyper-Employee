package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/17 16:37
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagApplyByPageReq {
    /*
     * 批次号
     * */
    @NotEmpty
    private String batchNo;
    /*
     * 页大小
     * */
    @NotNull
    private Integer pageSize;
    /*
     * 当前页数
     * */
    @NotNull
    private Integer currentPage;
    /*
     * 是否只显示异常数据
     * */
    private boolean onlyShowErrorFlag = false;
}
