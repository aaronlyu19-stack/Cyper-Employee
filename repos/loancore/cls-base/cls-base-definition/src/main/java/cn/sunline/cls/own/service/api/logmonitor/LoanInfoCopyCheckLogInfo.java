package cn.sunline.cls.own.service.api.logmonitor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 订单查询双写验证日志信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/15
 */
@Getter
@Setter
public class LoanInfoCopyCheckLogInfo extends LogMonitorBaseBo {

    /**
     * 方法名
     */
    private String method;
    /**
     * 比对条数
     */
    private boolean checkCount;
    /**
     * 比对数据
     */
    private boolean checkData;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private List<String> billNos;
    /**
     * 对客订单号
     */
    private List<String> cusOrderNos;
}
