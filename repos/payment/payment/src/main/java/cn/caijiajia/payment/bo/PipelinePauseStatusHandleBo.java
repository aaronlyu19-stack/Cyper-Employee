package cn.caijiajia.payment.bo;

import lombok.Data;

/**
 * @program payment-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/31 11:28
 */
@Data
public class PipelinePauseStatusHandleBo {

    private String afterIntervalMin;

    private String beforeIntervalDay;
}
