package cn.caijiajia.fundcore.job.esign.qinnobank.service;

/**
 * 证明请求通用接口
 */
public interface CommonProofIficateService {

    /**
     * 执行请求（API方式或文件方式）
     * @author bazhandao
     * @date 2023-06-02
     * @param certificateDto
     */
    void execute(CommonProofBankDto certificateDto);

}
