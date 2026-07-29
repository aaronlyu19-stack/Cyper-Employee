package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.enums.AccountFileType;
import io.swagger.annotations.ApiModel;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * 账户文件
 *
 * @author: wuqingwu
 * @create: 2025/05/20 16:47
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户文件对象")
public class AccountFileVo {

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
