package cn.caijiajia.hbloandeal.bo;


import lombok.Data;


/**
 * @Author: gyk
 * @Description: LendStrategy
 */
@Data
public class LendLogMonitorBo extends  LogMonitorExceptionBaseBo{

    private String apiName;

    private Integer times;
}
