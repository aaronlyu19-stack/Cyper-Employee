package cn.caijiajia.fundcore.service.fundcore.credit.sync;

import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.List;

/**
 * 协议号同步
 *
 * @Author wangjingyuan
 * @Date 2020/11/25 6:08 下午
 * @Version 1.0
 **/
public interface IContractNoSyncService {


    void syncContractNo(String bank, String cardNo, String uid, LendTransBo lendTransBo);

    List<CreditContractInfo> queryCreditContractInfos(String bank, String cardNo);

}
