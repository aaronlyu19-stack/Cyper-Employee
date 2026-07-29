package cn.caijiajia.fundcore.service.fundcore.file.pre.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferCompositeService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 光大合同上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-02 14:17
 * @Version 1.0
 **/
@Slf4j
@Service
public class CebTrustFixTransferService extends AbstractFileTransferService {

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private ESignTransferCompositeService eSignTransferCompositeService;

    @Override
    protected List<FileTransferNode> getTransferFiles(Date startDt) {
        // 查询放款成功，待上传合同的订单
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()))
                .andBizDateEqualTo(new DateTime(startDt).withTimeAtStartOfDay().toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        List<StageOrder> orders = stageOrderMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(orders)) {
            log.info("共{}条订单待上传合同", orders.size());
            List<FileTransferNode> ftBos = Lists.newArrayList();
            for (StageOrder order : orders) {
                // 针对参数做兼容
                LendForm lendForm = LendForm.builder().stageOrderNo(order.getStageOrderNo()).build();
                QuotaHandleResult lendResult = QuotaHandleResult.builder().applyNo(order.getTransSerial()).build();
                LendProcessParam param = LendProcessParam.builder().lendResult(lendResult).build();
                LendTransBo lendTransBo = LendTransBo.builder().bank(DbKeyThreadlocalStore.getBankThreadLocal())
                        .lendForm(lendForm).lendProcess(param).build();

                FileTransferNode node = eSignTransferCompositeService.transfer(lendTransBo);
                if (node != null) {
                    ftBos.add(node);
                    while (node.getNext() != null) {
                        ftBos.add(node.getNext());
                        node = node.getNext();
                    }
                }
            }
            return ftBos;
        } else {
            log.info("无待上传文件的订单");
        }
        return null;
    }
}
