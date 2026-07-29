package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadRequest;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwResponse;

/**
 * 封装 merch pay 和 paygw 代扣的交互
 */
public interface IAccountDataSyncPayGwClient {

    /**
     * 账户交易信息查询
     *
     * @param queryAccountTransInfoPayGwRequest
     * @return
     */
    QueryAccountTransInfoPayGwResponse queryAccountTransInfo(QueryAccountTransInfoPayGwRequest queryAccountTransInfoPayGwRequest);

    /**
     * 账户回执单信息查询
     *
     * @param queryAccountElectronicBillInfoPayGwRequest
     * @return
     */
    QueryAccountElectronicBillInfoPayGwResponse queryElectronicBillInfo(QueryAccountElectronicBillInfoPayGwRequest queryAccountElectronicBillInfoPayGwRequest);

    /**
     * 账户回执单下载
     *
     * @param req 请求信息
     *
     * @return 下载结果
     */
    ElectronicBillDownloadResponse downloadElectronicBill(ElectronicBillDownloadRequest req);

    /**
     * 刷新账户回执单下载地址
     *
     * @param req 网关请求接口参数
     *
     * @return 响应体
     */
    RefreshElectronicBillUrlPayGwResponse refreshElectronicBillUrl(RefreshElectronicBillUrlPayGwRequest req);

    /**
     * 账户余额信息查询
     *
     * @param queryAccountBalanceInfoPayGwRequest
     * @return
     */
    QueryAccountBalanceInfoPayGwResponse queryBalanceInfo(QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest);
}