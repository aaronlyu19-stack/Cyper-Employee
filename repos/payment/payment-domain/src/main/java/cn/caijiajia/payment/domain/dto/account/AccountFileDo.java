package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.enums.AccountFileType;
import lombok.*;

import java.util.Date;

/**
 * 账户文件
 *
 * @author: wuqingwu
 * @create: 2025/05/07 14:41
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountFileDo {
    private String accountId;
    private String fileNo;
    private AccountFileType fileType;
    private String fileName;
    private String fileDigest;
    private String bucketName;
    private String ossUrl;
    private String ftpPath;
    private String outBizSerial;
    private String outPath;
    private String extInfo;
    private String createBy;
    private Date createdAt;
    private Date updatedAt;
}
