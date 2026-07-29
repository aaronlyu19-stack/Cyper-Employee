package cn.caijiajia.hbloandeal.controller.enjoypay;

import cn.caijiajia.hbloandeal.common.constant.BillTypeEnum;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.GoodsOrderDetailResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.MyBillDetailResp;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.enjoypay.bill.EnjoyPayBillService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**ø
 * 还享花，我的账单
 *
 * @author wangtingting
 */
@RestController
@RequestMapping("/enjoyPayBill")
public class EnjoyPayBillController {

    @Autowired
    private EnjoyPayBillService enjoyPayBillService;

    @Autowired
    private CcpBaseService ccpBaseService;

    /**
     * 查询我的账单
     * hb_cash
     */
    @RequestMapping(value = "/getMyBillDetail", method = RequestMethod.GET)
    public MyBillDetailResp getMyBillDetail(Integer pageNo, String billTypeEnum) {
        ccpBaseService.verifySession();
        return enjoyPayBillService.getMyBillDetail(pageNo, StringUtil.isNotEmptyAndString(billTypeEnum)? BillTypeEnum.valueOf(billTypeEnum):null);
    }

    /**
     * 查询月账单
     */
    @RequestMapping(value = "/getMonthBillDetail", method = RequestMethod.GET)
    public MyBillDetailResp.RepayBillDetail getMonthBillDetail(String billCycle, Integer pageNo) {
        ccpBaseService.verifySession();
        return enjoyPayBillService.getMonthBillDetail(billCycle, pageNo);
    }

    /**
     * 商品详情
     */
    @RequestMapping(value = "/getGoodsInfo", method = RequestMethod.GET)
    public GoodsOrderDetailResp getGoodsInfo(String goodsOrderNo, String orderType) {
        ccpBaseService.verifySession();
        return enjoyPayBillService.getGoodsInfo(goodsOrderNo, orderType);
    }
}

