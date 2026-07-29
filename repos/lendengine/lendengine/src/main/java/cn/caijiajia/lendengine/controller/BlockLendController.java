package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.bo.block.BlockLend;
import cn.caijiajia.lendengine.common.bo.block.LendSource;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.req.BlockLendHandleReq;
import cn.caijiajia.lendengine.common.req.BlockLendOrderListReq;
import cn.caijiajia.lendengine.common.resp.BlockLendOrderListResp;
import cn.caijiajia.lendengine.common.resp.BlockLendSourceListResp;
import cn.caijiajia.lendengine.common.resp.LECommonResp;
import cn.caijiajia.lendengine.constant.BlockHandleType;
import cn.caijiajia.lendengine.service.blocklend.BlockLendPagingCondition;
import cn.caijiajia.lendengine.service.blocklend.IBlockLendService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.lendengine.controller.util.LERespUtil.respSuccess;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.controller
 * @Description: 异常订单处理
 * @date Date : 2018年07月12日 下午4:59
 */

@RestController
@RequestMapping("/lend/block")
public class BlockLendController {
    @Autowired
    private IBlockLendService blockLendService;

    /**
     * 异常订单查询
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/order_list", method = RequestMethod.GET)
    public BlockLendOrderListResp query(BlockLendOrderListReq req) {
        BlockLendOrderListResp blockLendOrderListResp = new BlockLendOrderListResp();
        BlockLendPagingCondition blockLendPagingCondition = new BlockLendPagingCondition();
        if (req.getPage() > 0) {
            blockLendPagingCondition.setPage(req.getPage());
        }
        blockLendPagingCondition.setAssetBank(req.getAssetBank());
        if (StringUtils.isBlank(req.getCreateBegin())
                || StringUtils.isBlank(req.getCreateEnd())
                || !NumberUtils.isParsable(req.getCreateBegin())
                || !NumberUtils.isParsable(req.getCreateEnd())
        ) {
            Date end = new Date();
            Date begin = DateUtils.addDays(end, -30);
            blockLendPagingCondition.setCreateBegin(begin);
            blockLendPagingCondition.setCreateEnd(end);
        } else {
            blockLendPagingCondition.setCreateBegin(new Date(NumberUtils.toLong(req.getCreateBegin())));
            blockLendPagingCondition.setCreateEnd(new Date(NumberUtils.toLong(req.getCreateEnd())));
        }
        blockLendPagingCondition.setLendSource(req.getLendSource());
        blockLendPagingCondition.setOrderNo(req.getOrderNo());
        if (req.getPageSize() > 0) {
            blockLendPagingCondition.setPageSize(req.getPageSize());
        }
        blockLendPagingCondition.setHandleType(req.getHandleType());
        blockLendPagingCondition.setOrderBy("create_at");
        PagingResult<BlockLend> pagingResult = blockLendService.queryOrderList(blockLendPagingCondition);
        blockLendOrderListResp.setPagingResult(pagingResult);
        return respSuccess(blockLendOrderListResp);
    }

    /**
     * 异常订单处理
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/handle", method = RequestMethod.POST)
    public LECommonResp handle(@RequestBody BlockLendHandleReq req) {
        LECommonResp leCommonResp = new LECommonResp();
        blockLendService.handle(req.getAssetBizSerial(), BlockHandleType.valueOf(req.getHandleType()),
                req.getHandleMsg(), req.getOperator());
        return respSuccess(leCommonResp);

    }

    /**
     * 借款源列表查询
     *
     * @return
     */
    @RequestMapping(value = "/lendsource_list", method = RequestMethod.GET)
    public BlockLendSourceListResp lendSourceList() {
        List<LendSource> lendSourceList = blockLendService.queryLendSourceList();
        return respSuccess(BlockLendSourceListResp.builder().lendSourceList(lendSourceList).build());
    }
}
