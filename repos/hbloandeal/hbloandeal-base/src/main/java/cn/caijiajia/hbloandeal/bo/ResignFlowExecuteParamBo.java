package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 二次签约流程执行参数
 *
 * @author hh～～
 * @date 2022/6/30 6:29 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignFlowExecuteParamBo {

    private Integer executeTimes;

    private Integer executeTimeOut;

    private String resignUrl;

}
