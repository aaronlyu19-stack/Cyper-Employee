package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于凭证流程的相关配置
 *
 * @auth ：majc
 * @date ：2025/2/26
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertFlowConfigBo {


    /**
     * 流程限制天数
     */
    private Integer pausedLimitDay = 2;

    /**
     * 查询等待分钟， 用于跳过申请后资方处理的时间
     */
    private Integer queryWaitMinute = 2;


    /**
     * 查询等待分钟， 用于跳过申请后资方处理的时间
     */
    private Integer failWaitMinute = 60;

}
