package cn.caijiajia.hbloandeal.bo;

import lombok.Data;

/**
 * @Author: gyk
 * @Description: 接口异常日志记录基础类
 */
@Data
public class LogMonitorExceptionBaseBo {

    private String respCode;

    private String respMsg;

    private String devMsg;

}
