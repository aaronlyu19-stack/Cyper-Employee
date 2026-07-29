package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;

/**
 * 证明请求通用接口
 */
public interface FundCertificateService {

    /**
     * 根据bank判断当前的实现类是否支持该资方
     * @author bazhandao
     * @date 2023-06-02
     * @param bank
     * @return
     */
    boolean isSupport(String bank);

    /**
     * 执行请求（API方式或文件方式）
     * @author bazhandao
     * @date 2023-06-02
     * @param certificateDto
     */
    void execute(FundCertificateDto certificateDto);

}
