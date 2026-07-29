package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.bo.cert
 * @BelongsProject: fundcore
 * @Description：代偿&放款凭证获取job执行外部参数
 * @date 3/22/23 1:50 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CertExternalData {

    /**
     * 获取文件类型 代偿/放款
     */
    private List<String> types;

    /**
     * 获取日期以当前推前几天 为负数
     */
    private Integer diffDay = -1;

    /**
     * 指定执行日期
     */
    private Date targetDay;

    /**
     * 源代偿证明路径
     */
    private String compensationCertPath;

    /**
     * 目标代偿证明路径
     */
    private String targetCompensationCertPath;

    /**
     * 源放款证明路径
     */
    private String loanCertPath;

    /**
     * 目标代偿证明路径
     */
    private String targetLoanCertPath;

    /**
     * 源结清证明路径
     */
    private String settleCertPath;

    /**
     * 目标结清证明路径
     */
    private String targetSettleCertPath;

    /**
     * 资方bank（用以设置数据库）
     */
    private String bank;

    /**
     * 传输方式 （fileGw 特殊字符替换  S3 文件更名）
     */
    private String transferType;

    /**
     * 放款凭证文件传输接口
     */
    private String loanInterfaceId;

    /**
     * 代偿凭证文件传输接口
     */
    private String compensationInterfaceId;

    /**
     * 结清证明传输接口
     */
    private String settleInterfaceId;

    /**
     * 文件后缀过滤
     */
    private String endWith;

    /**
     * 分割标记
     */
    private String splitTag;


    /**
     * 结清证文件名分割标记
     */
    private String settleSplitTag;

    /**
     * oss一次下载最大数量 最小为 2 最大 1000
     */
    private Integer maxNum;

    /**
     * fileGw to s3 方式 需要用到bankFileDate 避免多次数据库io
     */
    private List<String> useBankFileDate;

    /**
     * fileGw to s3 方式 是否需要存db 默认为true
     */
    private Boolean saveDbFromFtoS = true;

    /**
     * fileGw to s3 方式 改变bizDt的值
     */
    private Integer diffBizDt = 0;

    /**
     * 是否需要bank_file_date 如果不需要 仅支持s2s且以oss上的时间目录覆盖表数据
     */
    private Boolean needModifyBankFileDate = true;


    /**
     * 使用接口路径直接 将 sftp 文件转换到 OSS 上
     */
    private List<String> useInterfacePath;


}
