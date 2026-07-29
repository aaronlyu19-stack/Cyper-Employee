package cn.caijiajia.fundcore.bo.cert;

import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.bo.cert
 * @BelongsProject: fundcore
 * @Description：对该类的描述（该类的功能）
 * @date 4/5/23 9:48 AM
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertDataInfoBo {

    private String uid;

    private String bankFileDate;

    private String bankCode;

    private String bankName;

    private String certType;

    private String sourceOssIndex;

    private String targetOssIndex;

    private String orderNo;

    private String bucketName;

    private String loanReceiptNo;

    private String pullStatus;

    private String rsv1;

    private String rsv2;

    private String rsv3;

    private StageOrder stageOrder;

}
