package cn.caijiajia.repayengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/06/29 09:56
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanRepayTotalComponent {


    private String stageOrderNo;

    private String stagePlanNo;

    private Integer stageNo;

    private List<RepayTotalComponentInfo> repayComponentInfoList;

    /**
     * 账期号
     */
    private String billNo;
}
