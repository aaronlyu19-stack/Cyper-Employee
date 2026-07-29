package cn.caijiajia.lendengine.common.preloan;

import lombok.Data;

/**
 * 接口异常日志记录基础类
 *
 * @author: 郭永康
 * @date 2024-04-23 15:15
 */
@Data
public class LogMonitorExceptionBaseBo {

    private String respCode;

    private String respMsg;

    private String devMsg;

}
