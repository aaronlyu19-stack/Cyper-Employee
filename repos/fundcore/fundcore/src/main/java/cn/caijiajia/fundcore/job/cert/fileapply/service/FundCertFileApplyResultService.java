package cn.caijiajia.fundcore.job.cert.fileapply.service;

import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyResultDto;

/**
 * 证明请求结果处理接口
 *
 * @author wanweiying
 * @className FundCertFileApplyResultService
 * @date 2025/10/27 16:39
 */
public interface FundCertFileApplyResultService {

    /**
     * 执行请求
     * @Author: wwy
     * @Date: 2025/10/23 11:29:58
     * @Params: [fundCertFileApplyDto]
     * @Return: void
     */
    void execute(FundCertFileApplyResultDto fundCertFileApplyResultDto);
}
