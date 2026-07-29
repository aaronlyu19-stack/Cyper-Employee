package cn.caijiajia.fundcore.job.image.htbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.HtFixImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 华通银行影像重新上传
 * 支持传日期，用户uid数组
 * @Author: zhanghua
 * @CreateDate: 2019/11/7 6:26 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/7 6:26 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@HtbankJobActive
@JobInfo(jobName = "htbankImageRepushJob")
@Slf4j
public class HtbankImageRepushJob extends AbstractFileGenAndTransferJob {
    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 设置动态数据源路由Key为HTBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }

    /**
     * 获取业务类型
     *
     * @return
     */
    @Override
    public FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.IMAGEFILE;
    }

    /**
     * 执行业务处理逻辑
     *
     * @param externalData
     * @return
     */
    @Override
    public void executeInternal(String externalData) {
        // 判断是否有限制日期
        try {
            HtFixImageBo htFixImageBo = JSONObject.parseObject(externalData, HtFixImageBo.class);
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();

            createGenFlowParam(htFixImageBo);
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
        return;
    }

    protected void createGenFlowParam(HtFixImageBo htFixImageBo) {
        if (!CollectionUtils.isEmpty(htFixImageBo.getBizDate())) {
            for (String bizDate : htFixImageBo.getBizDate()) {
                List<StageOrder> ordersByBizDate = stageOrderService.getOrdersByBizDate(DateUtils.stringToDate(bizDate, DateStyle.YYYYMMDD));
                for (StageOrder stageOrder : ordersByBizDate) {
                    BfFlowParam bfFlowParam = getBfFlowParam(stageOrder.getFund(), htFixImageBo.getBizKey(), stageOrder);
                    bizFlowFactory.createBizFlowBatch(Arrays.asList(bfFlowParam));
                }

            }
        }
        if (!CollectionUtils.isEmpty(htFixImageBo.getOrderNoList())) {
            for (String orderNo : htFixImageBo.getOrderNoList()) {
                StageOrder stageOrderByStageOrderNo = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                BfFlowParam bfFlowParam = getBfFlowParam(stageOrderByStageOrderNo.getFund(), htFixImageBo.getBizKey(), stageOrderByStageOrderNo);
                bizFlowFactory.createBizFlowBatch(Arrays.asList(bfFlowParam));
            }
        }
    }

    private BfFlowParam getBfFlowParam(String bank, String bsKey, StageOrder stageOrder) {
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s", stageOrder.getStageOrderNo(), seqNo);
        LendForm lendForm = new LendForm();
        lendForm.setUid(stageOrder.getUid());
        lendForm.setBank(bank);
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm)
                .dataJson(new JSONObject())
                .lendProcess(LendProcessParam.builder()
                        .applyNo(stageOrder == null ? null : stageOrder.getTransSerial())
                        .entrustDt(stageOrder.getBizDate())
                        .build())
                .build();
        lendTransBo.setBank(bank);
        BfFlowParam bfFlowParam = BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(lendTransBo).build();
        return bfFlowParam;
    }
}
