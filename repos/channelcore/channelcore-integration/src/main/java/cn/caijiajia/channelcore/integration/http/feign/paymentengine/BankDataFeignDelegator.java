package cn.caijiajia.channelcore.integration.http.feign.paymentengine;

import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 获取支持的银行
 * @author wuxiaoxing
 * @date 2025/1/8 10:01
 */
@Service
public class BankDataFeignDelegator {

    @Autowired
    private BankDataFeignClient bankDataFeignClient;

    /**
     * 获取银行列表
     *
     * 根据资产银行和资产ID查询支持的银行列表此方法构建了一个银行信息查询请求对象，
     * 指定银行类型为支持基金或收支绑卡的银行，并包含资产银行和资产ID信息，
     * 然后通过Feign客户端调用远程服务获取银行列表
     *
     * @param assetBank 资产银行代码，用于指定查询的银行范围
     * @param assetId 资产ID，用于进一步限定查询条件
     * @return 返回一个包含银行信息查询响应对象的列表
     */
    public List<BankInfoQueryResp> getBankList(String assetBank,String assetId){

        // 构建银行信息查询请求对象
        BankInfoQueryReq bankInfoQueryReq = BankInfoQueryReq.builder()
                .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.getCode())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();

        // 调用Feign客户端方法获取银行列表
        return bankDataFeignClient.getBankList(bankInfoQueryReq);
    }
}
