package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.fundcore.bo.cert.CertExternalData;

/**
 * 代偿&放款 凭证处理 通常处理类
 */
public interface CertDealService extends CertSupportBank {

    /**
     * 文件转存
     *
     * @param certExternalData 配置信息
     * @return
     */
    void transferFile(CertExternalData certExternalData);

}
