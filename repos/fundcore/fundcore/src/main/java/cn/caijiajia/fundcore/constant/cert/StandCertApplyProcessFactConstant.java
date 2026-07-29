package cn.caijiajia.fundcore.constant.cert;

/**
 * 凭证申请 流程节点 fact
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
public class StandCertApplyProcessFactConstant {

    /**
     * 是否需要查询凭证结果
     */
    public static final String NEED_QUERY_CERT_RESULT = "needQueryCertResult";
    /**
     * 是否需要生成合同
     */
    public static final String NEED_GENERATE_CONTRACT = "needGenerateContract";

    /**
     * 凭证是否需要回灌
     */
    public static final String CERT_NEED_RECHARGE = "certNeedReCharge";
    /**
     * 凭证申请结果
     */
    public static final String CERT_APPLY_RESULT = "certApplyResult";

    /**
     * 是否需要调用文件网关转存
     */
    public static final String NEED_TRANSFER_FILEGW = "needTransferFileGw";

    /**
     * 是否需要下载
     */
    public static final String NEED_DOWNLOAD_CERT_RESULT = "needDownloadCertResult";
}
