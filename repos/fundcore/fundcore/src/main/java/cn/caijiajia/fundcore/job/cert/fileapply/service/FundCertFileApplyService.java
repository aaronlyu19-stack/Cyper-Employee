package cn.caijiajia.fundcore.job.cert.fileapply.service;

import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyDto;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;

/**
 * 证明请求接口
 *
 * @author wanweiying
 * @className FundCertFileApplyService
 * @date 2025/10/23 11:26
 */
public interface FundCertFileApplyService {

   /**
    * 执行请求
    * @Author: wwy
    * @Date: 2025/10/23 11:29:58
    * @Params: [fundCertFileApplyDto]
    * @Return: void
    */
    void execute(FundCertFileApplyDto fundCertFileApplyDto);
}
