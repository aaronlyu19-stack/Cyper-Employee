package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.merchpay;

import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooMerchPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooMerchPaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooCorporateMerchPaySubmitReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooMerchPayResultReq;
import cn.caijiajia.payment.util.MoneyUtil;
import com.google.common.collect.Lists;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
public class BaoFooMerchPayReqBuilder {

    private BaoFooMerchPayReqBuilder() {
    }

    public static BaoFooMerchPaySubmitInnerReq buildCorporateMerchPaySubmitReq(BaoFooCorporateMerchPaySubmitReq req) {
        BaoFooMerchPaySubmitInnerReq.TransReqData transReqData = BaoFooMerchPaySubmitInnerReq.TransReqData.builder()
            .transNo(req.getBizSerial())
            .transMoney(MoneyUtil.fenLong2YuanBigDecimal(req.getAmount()).toString())
            .toProName(req.getProvinceName())
            .toCityName(req.getCityName())
            .toAccDept(req.getBranchBankName())
            .toAccName(req.getAccountName())
            .toAccNo(req.getAccountNo())
            .toBankName(req.getBankName())
            .build();

        return BaoFooMerchPaySubmitInnerReq.builder()
            .transContent(BaoFooMerchPaySubmitInnerReq.TransContent.builder()
                .transReqDataLists(Lists.newArrayList(BaoFooMerchPaySubmitInnerReq.TransReqDataList.builder()
                    .transReqDatas(Lists.newArrayList(transReqData))
                    .build()))
                .build())
            .build();
    }

    public static BaoFooMerchPayResultInnerReq buildCorporateMerchPayResultReq(BaoFooMerchPayResultReq req) {
        return BaoFooMerchPayResultInnerReq.builder()
            .transContent(BaoFooMerchPayResultInnerReq.TransContent.builder()
                .transReqDataLists(Lists.newArrayList(BaoFooMerchPayResultInnerReq.TransReqDataList.builder()
                    .transReqDatas(Lists.newArrayList(BaoFooMerchPayResultInnerReq.TransReqData.builder()
                        .transNo(req.getOriginBizSerial())
                        .build()))
                    .build()))
                .build())
            .build();
    }
}
