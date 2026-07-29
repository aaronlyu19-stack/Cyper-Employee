package cn.caijiajia.lendengine.common.preloan;


import lombok.Data;


/**
 * 接口异常日志记录
 *
 * @author: 郭永康
 * @date 2024-04-23 15:18
 */
@Data
public class LendLogMonitorBo extends  LogMonitorExceptionBaseBo{

    private String apiName;

    private Integer times;
}
