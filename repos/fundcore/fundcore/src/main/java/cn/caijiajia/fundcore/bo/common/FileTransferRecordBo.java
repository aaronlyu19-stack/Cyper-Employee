package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 文件传输bo类
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferRecordBo {

    /**
     * 流水号，与上传业务流 流水号一直
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String stageOrderNo;

    private String uid;

    /**
     * 文件类型
     * cn.caijiajia.fundcore.constant
     */
    private String fileType;

    private List<String> fileTypes;

    /**
     * 文件传输类型
     * sftp http url
     */
    private String transferType;

    /**
     * 传输状态
     */
    private String status;

    /**
     * 身份证有效期开始日期
     */
    private String idCardStart;

    /**
     * 身份证有效期结束日期
     */
    private String idCardEnd;

    /**
     * 协议模板名称
     */
    private String contractName;

    /**
     * 身份证有效期结束日期
     */
    private String filePath;

    /**
     * 文件传输时间
     */
    private Date transferTime;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 失败原因
     */
    private String failReason;


}
