package cn.caijiajia.lendengine.service.blocklend;

import cn.caijiajia.lendengine.common.bo.block.BlockLend;
import cn.caijiajia.lendengine.common.bo.block.LendSource;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.constant.BlockHandleType;

import java.util.List;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.service.blocklend
 * @Description: 异常订单处理接口
 * @date Date : 2018年07月12日 下午5:01
 */
public interface IBlockLendService {

    /**
     * 查询异常订单
     *
     * @param blockLendPagingCondition
     * @return
     */
    PagingResult<BlockLend> queryOrderList(BlockLendPagingCondition blockLendPagingCondition);

    /**
     * 保存异常订单
     *
     * @param blockLend
     * @param operator
     */
    void save(BlockLend blockLend, String operator);

    /**
     * 处理异常订单
     *
     * @param assetBankBizSerial
     * @param handleType
     * @param handleMsg
     * @param operator
     */
    void handle(String assetBankBizSerial, BlockHandleType handleType, String handleMsg, String operator);

    /**
     * 通过redis查询是否人工介入
     *
     * @param assetBankBizSerial
     * @return
     */
    boolean isHandling(String assetBankBizSerial);

    /**
     * 查询可用的借款源列表
     *
     * @return
     */
    List<LendSource> queryLendSourceList();
}
