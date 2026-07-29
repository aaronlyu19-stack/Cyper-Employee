package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/1
 * time 下午6:02
 *
 * @author lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanInfoTempBo {
    private String orderNo;

    private Integer principal;

    private List<PlanInfoTemp> planInfoList;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanInfoTemp {
        private Integer fee;

        private Integer amount;

        private int stageNo;

        private Integer principal;

        private long repaymentDate;

    }
}
