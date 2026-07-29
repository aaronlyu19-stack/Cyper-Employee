package cn.caijiajia.payment.domain.bo.filegw;

import lombok.Data;

import java.util.Map;

/**
 * 文件转移处理结果基类
 * @version 1.0.0
 * @date 2021/12/3
 */
@Data
public class TransferBaseResult {

    /**
     * 文件传输成功
     */
    public static final String RESULT_STATUS_SUCCESS = "SUCCESS";

    /**
     * 状态 SUCCESS、FAILED
     */
    private String status;
    /**
     * 响应code
     */
    private String code;
    /**
     * 响应描述
     */
    private String message;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 目的路径,全路径
     */
    private String dstPath;

    /**
     *  拓展字段，如存放fundgw的返回参数
     */
    private Map<String, Object> extField;

}
