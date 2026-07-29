package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.htbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.obtaindata.riskaccountengine.ObtainLimitService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 授信额度
 */
@Slf4j
@Service
public class HtbankbankPromoteAndTransferService {

    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private ObtainLimitService obtainLimitService;


    public String getGenInfos(String execDt) {
        List<String> uids;
        List<String> tasks = new ArrayList<>();
        if (execDt.contains(":")) {
            String[] dateStrAry = execDt.split(":");
            Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
            StageOrderExample stageOrderExample = new StageOrderExample();
            stageOrderExample.createCriteria().andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                    .andBizDateBetween(beginDate, endDate)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stageOrderExample.setOrderByClause("uid limit 2000");
            uids = stageOrderMapper.selectByExampleToUid(stageOrderExample);
        } else {
            Date beginDate = DateUtils.stringToDate(execDt, DateStyle.YYYYMMDD);
            StageOrderExample stageOrderExample = new StageOrderExample();
            stageOrderExample.createCriteria().andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                    .andBizDateEqualTo(beginDate)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stageOrderExample.setOrderByClause("uid limit 2000");
            uids = stageOrderMapper.selectByExampleToUid(stageOrderExample);
        }
        while (CollectionUtils.isNotEmpty(uids)) {
            uids.stream().forEach(uid -> {
                StringBuilder stringBuilder = new StringBuilder();
                Map<String, Integer> result = obtainLimitService.getCreditLimit(uid);
                for (Map.Entry<String, Integer> vo : result.entrySet()) {
                    BigDecimal amount = vo.getValue() != null && vo.getValue() != 0 ? BigDecimal.valueOf(vo.getValue()).multiply(new BigDecimal("1.8")) : new BigDecimal(5000000);
                    stringBuilder.append(vo.getKey())
                            .append("|").append(new BigDecimal(Math.min(amount.intValue(), 5000000)).divide(new BigDecimal("100"))).append(System.getProperty("line.separator"));
                }
                tasks.add(stringBuilder.toString());
            });
            if (execDt.contains(":")) {
                String[] dateStrAry = execDt.split(":");
                Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                StageOrderExample stageOrderExample = new StageOrderExample();
                stageOrderExample.createCriteria().andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                        .andBizDateBetween(beginDate, endDate)
                        .andUidGreaterThan(uids.get(uids.size() - 1))
                        .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                stageOrderExample.setOrderByClause("uid limit 2000");
                uids = stageOrderMapper.selectByExampleToUid(stageOrderExample);
            } else {
                Date beginDate = DateUtils.stringToDate(execDt, DateStyle.YYYYMMDD);
                StageOrderExample stageOrderExample = new StageOrderExample();
                stageOrderExample.createCriteria().andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                        .andBizDateEqualTo(beginDate)
                        .andUidGreaterThan(uids.get(uids.size() - 1))
                        .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                stageOrderExample.setOrderByClause("uid limit 2000");
                uids = stageOrderMapper.selectByExampleToUid(stageOrderExample);
            }
        }
        StringBuilder str = new StringBuilder();
        tasks.stream().forEach(s -> str.append(s));
        return str.toString();
    }

    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    public void genAndTransfer(String execDt, String bank, FileGenTypeEnum fgType) {
        try {
            DATE_STR.set(execDt);
            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());

        } catch (Exception e) {
            log.warn("genAndTransfer异常{}", e);
        } finally {
            DATE_STR.remove();
        }
    }


    @Autowired
    private SequenceUtil sequenceUtil;

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, String time) {
        if (StringUtils.isBlank(time)) {
            time = DATE_STR.get();
        }
        String bsKey = "ccicbank_settle_file";
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s", bank, fgType, seqNo);
        //产品码_渠道码_PayDetail_yyyymmdd.txt
        String fileName = "HTbank" + fgType;
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank)
                .fileGenType(fgType).ext(time).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }
}
