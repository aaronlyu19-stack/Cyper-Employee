package cn.caijiajia.fundcore.service.pipeline.certapply.service;


import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * 凭证参数生成接口
 *
 * @author huchen
 * @date 2025/10/14
 */
public interface ICerParamGenerateService {
    /**
     * build req params
     *
     * @param bankVoucherCreatedReq bankVoucherCreatedReq
     * @param lendTransBo lendTransBo
     * @return {@link BankVoucherCreatedReq }
     */
    default BankVoucherCreatedReq buildReqParams(BankVoucherCreatedReq bankVoucherCreatedReq, LendTransBo lendTransBo) {
        return bankVoucherCreatedReq;
    }
}
