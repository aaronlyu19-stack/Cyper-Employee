package cn.caijiajia.fundcore.job.certificate.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 回盘结果Dto
 * @author bazhandao
 * @date 2023-06-02
 *
 */
@Getter
@Setter
@Builder
public class FundCertificateResultDto {

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 业务类型
     */
    private String certType;

    /**
     * 文件名路径
     */
    private String filePath;

    private String bankFileDate;

    /**
     * 状态
     */
    private String status;

    /**
     * 消息
     */
    private String msg;

}
