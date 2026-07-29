package cn.caijiajia.hbloandeal.bo.h5;

import cn.caijiajia.hbloandeal.common.resp.h5.H5TryLendResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 对应风险补件项弹窗按钮信息
 *
 * @author hh～～
 * @date 2022/2/23 下午3:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RiskBlockInfoBo {

    /**
     * 弹窗提示信息
     */
    private String blockMessage;

    /**
     * 左按钮信息
     */
    private H5TryLendResp.Button negativeInfo;

    /**
     * 右按钮信息，如果只有一个按钮则直接放在右按钮里面
     */
    private H5TryLendResp.Button positiveInfo;

}
