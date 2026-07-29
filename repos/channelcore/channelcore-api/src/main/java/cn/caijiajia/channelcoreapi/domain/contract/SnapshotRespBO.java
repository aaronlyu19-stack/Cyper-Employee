package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.esign.common.enums.ContractRechargeType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * @author 黄士民
 * @date 2025/3/4 10:40
 */
@Getter
@Setter
@ToString
public class SnapshotRespBO {

    private Long snapshotId;
    private Long detailId;
    private String reqSerial;
    private String bizSerial;
    private String templateCode;
    private String templateName;
    private String protocolType;
    private String protocolBody;
    private String borrowerUid;
    private String borrowerName;
    private String borrowerMobile;
    private Date contractCreatedAt;
    //  协议名称 即 协议模板名
    private String name;
    private Integer version;
    private String status;
    private String filePath;
    private String imagePath;
    private String failedReason;
    private Date failTime;
    private String bucketName;
    private Date createdAt;
    private String params;
    private String useStep;
    //协议类型
    private String contractType;
    /**
     * 放款机构
     */
    private String bank;
    private Date expiryDate;

    //授权时间
    private Date authTime;
    //签章时间
    private Date sealTime;

    /**
     * 回灌文件路径
     */
    private String filePath2;
    /**
     * 回灌枚举
     */
    private ContractRechargeType contractRechargeType;

    private byte[] fileStream;

    //pdf校验信息
//    private PdfVerifyResult pdfVerifyResult;

    //协议快照异常标
//    private List<String> tags;
}
