package cn.caijiajia.lendengine.service.impl.blocklend;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.bo.LESetOrderFailReq;
import cn.caijiajia.lendengine.common.bo.block.BlockLend;
import cn.caijiajia.lendengine.common.bo.block.LendSource;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.BlockLendConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BlockHandleType;
import cn.caijiajia.lendengine.domain.TBlockLend;
import cn.caijiajia.lendengine.domain.TBlockLendExample;
import cn.caijiajia.lendengine.mapper.TBlockLendMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.blocklend.BlockLendPagingCondition;
import cn.caijiajia.lendengine.service.blocklend.IBlockLendService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.github.pagehelper.ISelect;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.service.impl.blocklend
 * @Description: todo
 * @date Date : 2018年07月12日 下午5:01
 */

@Service
@Slf4j
public class BlockLendServiceImpl implements IBlockLendService {

    @Autowired
    private TBlockLendMapper tBlockLendMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    @Qualifier("lendengineRedisClient")
    private RedisClient redisClient;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private Configs configs;

    /**
     * 查询异常订单
     *
     * @param blockLendPagingCondition
     * @return
     * @throws CjjServerException
     */
    @Override
    public PagingResult<BlockLend> queryOrderList(BlockLendPagingCondition blockLendPagingCondition) throws CjjServerException {
        final Map<String, Object> params = Maps.newHashMap();
        params.put("orderNo", blockLendPagingCondition.getOrderNo());
        params.put("lendSource", blockLendPagingCondition.getLendSource());
        params.put("assetBank", blockLendPagingCondition.getAssetBank());
        params.put("createBegin", blockLendPagingCondition.getCreateBegin());
        params.put("createEnd", blockLendPagingCondition.getCreateEnd());
        params.put("handleType", blockLendPagingCondition.getHandleType());
        params.put("orderBy", blockLendPagingCondition.getOrderBy());
        params.put("orderDirection", blockLendPagingCondition.getOrderDirection());
        PageInfo<TBlockLend> pageInfo = PageHelper.startPage(blockLendPagingCondition.getPage(),
                blockLendPagingCondition.getPageSize()).doSelectPageInfo(new ISelect() {
            @Override
            public void doSelect() {
                tBlockLendMapper.selectBlockLends(params);
            }
        });
        PagingResult<BlockLend> pagingResult = new PagingResult<>();
        pagingResult.setRecords(decorateBlockLendList(pageInfo.getList()));
        pagingResult.setRecordCount(pageInfo.getTotal());
        pagingResult.setPageCount(pageInfo.getPages());
        pagingResult.setPage(blockLendPagingCondition.getPage());
        pagingResult.setPageSize(blockLendPagingCondition.getPageSize());
        if (blockLendPagingCondition.getPage() < pageInfo.getPages()) {
            pagingResult.setHasMore(true);
        }
        return pagingResult;

    }

    /**
     * 保存异常订单
     *
     * @param blockLend
     * @param operator
     */
    @Transactional(value = "lendengineTransactionManager")
    @Override
    public void save(BlockLend blockLend, String operator) {
        TBlockLend tBlockLend = new TBlockLend();
        tBlockLend.setCreateBy(operator);
        tBlockLend.setUpdateBy(operator);
        tBlockLend.setOrderNo(blockLend.getOrderNo());
        tBlockLend.setLendSource(blockLend.getLendSource());
        tBlockLend.setAssetBank(blockLend.getAssetBank());
        tBlockLend.setAssetBankBizSerial(blockLend.getAssetBankBizSerial());
        tBlockLend.setHandleMsg(blockLend.getHandleMsg());
        tBlockLend.setBlockHandleType(blockLend.getBlockHandleType());
        tBlockLend.setBlockDesc(blockLend.getBlockDesc());
        tBlockLend.setBlockStatus(blockLend.getBlockStatus());
        tBlockLend.setApplyTime(blockLend.getApplyTime());
        tBlockLend.setAssetProductId(blockLend.getAssetProductId());
        tBlockLendMapper.insertSelective(tBlockLend);
    }

    /**
     * 处理异常订单
     *
     * @param assetBankBizSerial
     * @param handleType
     * @param handleMsg
     * @param operator
     * @throws CjjServerException
     */
    @Transactional(value = "lendengineTransactionManager")
    @Override
    public void handle(String assetBankBizSerial, BlockHandleType handleType, String handleMsg, String operator)
            throws CjjServerException {
        String key = BlockLendServiceImpl.class.getName() + ":" + assetBankBizSerial;
        TBlockLendExample tBlockLendExample = new TBlockLendExample();
        tBlockLendExample.createCriteria().andAssetBankBizSerialEqualTo(assetBankBizSerial);
        TBlockLend tBlockLend = tBlockLendMapper.selectByExample(tBlockLendExample).get(0);

        //异常情况判断
        if (!BlockHandleType.isUnHandled(tBlockLend.getBlockHandleType())
                || isHandling(tBlockLend.getAssetBankBizSerial())) {
            //抛出修改异常信息
            throw ExceptionUtils.newServerException(ErrorRspCode.ILLEGAL_STATUS_UPDATE, tBlockLend.getOrderNo(),
                    tBlockLend.getBlockHandleType(), handleType);
        }

        try {
            //止轮询，将轮询标志放入redis
            if (BlockHandleType.isBizOrderFailed(handleType.name())) {
                redisClient.set(key, "bizOrderFailed");
            }

            //调用BG接口置失败
            LESetOrderFailReq setOrderFailReq = new LESetOrderFailReq();
            setOrderFailReq.setStageOrderNo(tBlockLend.getOrderNo());
            setOrderFailReq.setOperator(operator);
            setOrderFailReq.setStatus(handleType.name());
            setOrderFailReq.setBankEnum(BankEnum.valueOf(tBlockLend.getAssetBank()));
            setOrderFailReq.setAssetId(tBlockLend.getAssetProductId());
            lendengineProducer.sendBlockLendResult(setOrderFailReq);

            //记录操作日志以及止轮询标志
            tBlockLend.setBlockHandleType(handleType.name());
            tBlockLend.setUpdateBy(operator);
            tBlockLend.setHandleMsg(StringUtils.left(handleMsg, 127));

            //version控制
            tBlockLendExample.createCriteria().andVersionNumberEqualTo(tBlockLend.getVersionNumber());
            if (tBlockLendMapper.updateByExampleSelective(tBlockLend, tBlockLendExample) == 0) {
                //状态变更未成功
                throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, tBlockLend.getOrderNo());
            }
        } finally {
            //移除止处理中数据
            if (BlockHandleType.isBizOrderFailed(handleType.name())) {
                redisClient.delete(key);
            }
        }

    }

    /**
     * 判断订单是否是异常处理中的状态
     *
     * @param assetBankBizSerial
     * @return
     */
    @Override
    public boolean isHandling(String assetBankBizSerial) {
        String key = BlockLendServiceImpl.class.getName() + ":" + assetBankBizSerial;
        return (redisClient.get(key) != null
                && StringUtils.isNotEmpty(redisClient.get(key)));
    }

    /**
     * 查询可用的借款源列表
     *
     * @return
     */
    @Override
    public List<LendSource> queryLendSourceList() {
        List<LendSourceCode> lendSourceCodeMap = EnumUtils.getEnumList(LendSourceCode.class);
        List<LendSource> lendSourceList = Lists.newArrayList();
        for (LendSourceCode item : lendSourceCodeMap) {
            lendSourceList.add(LendSource.builder().name(item.name()).desc(LendUtils.calcChannel(item)).build());
        }
        return lendSourceList;
    }


    /**
     * 将tBlockLend转换成BlockLend对象，并设置是否可以手动关闭订单
     *
     * @param list 原始数据库对象list
     * @return 已修饰的待返回对象list
     */
    private List<BlockLend> decorateBlockLendList(List<TBlockLend> list) {
        List<BlockLend> respList = ConvertUtils.convertByMapper(list, BlockLend.class, modelMapper);
        BlockLendConfig config = configs.getBlockLendConfig();
        if (BlockLendConfig.isManualHandleNotEmpty(config)) {
            Map<String, Boolean> manualHandleBanks = config.getManualHandleBanks();
            for (BlockLend item : respList) {
                if (StringUtils.isNotEmpty(item.getAssetBank())) {
                    item.setManualHandle(BooleanUtils.isTrue(manualHandleBanks.get(item.getAssetBank())));
                }
            }
        }
        return respList;
    }
}
